package wiki.ecohub.ecocrates.crates.ui.roll

import wiki.ecohub.ecocrates.crates.model.roll.ChoiceRolls
import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.roll.Roll
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.crates.service.roll.RollOptions
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.menus.helper.getConfigItem
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.mask.FillerMask
import wiki.ecohub.modules.menus.slot.mask.MaskItems

private const val WIN_PITCH = 1.4f
private const val BASE_SET_PITCH = 0.8
private const val SET_PITCH_RANGE = 0.6

/**
 * A scratchcard: the player scratches cards off until they turn up to-match copies
 * of the same reward, and that reward is what they win.
 *
 * The card is dealt when the roll starts. to-match slots hold each winning reward, one
 * set per reward, and a losing reward never gets more than to-match - 1 copies, so it
 * can tease a set but never complete one. However the player scratches, the only sets
 * on the card are the rewards the crate already picked for them. With several rewards
 * the player scratches until every set is found, and the card grows a row if it needs
 * one to fit the extra sets.
 *
 * The only thing that isn't left to chance is an instant win: completing a set
 * before min-scratches moves the winner under a card that hasn't been scratched
 * yet. The player can't see unscratched cards, so it stays hidden, and past the
 * floor the card behaves exactly as it was dealt.
 *
 * In `scratch`: Show what was under the rest, so the near misses are visible.
 *
 * In `scratch`: Part of the set: the pitch climbs with every one found.
 *
 * `isTooEarlyToWin`: Whether scratching the card would complete a set sooner than the floor allows.
 *
 * `moveWinnerElsewhere`: Swap the winning card out of the slot and into a card the player hasn't
 * scratched, so the pair lands later. Silent - unscratched cards give nothing away.
 *
 * In `moveWinnerElsewhere`: Straight swap, so the cards are only ever rearranged - every reward keeps
 * the number of copies it was dealt, and no loser can grow into a set.
 */
class RollMatch private constructor(
    options: RollOptions
) : Roll {
    private val plugin = options.environment.plugin
    private val openingPlayers = options.environment.openingPlayers
    override val rewards: List<Reward> = options.rewards
    override val source: RewardSource = options.source
    override val player: Player = options.player
    override val location: Location = options.location
    override val isReroll: Boolean = options.isReroll
    override val method: OpenMethod = options.method

    override val reward: Reward = rewards.first()

    private val maxCardRows = ChoiceRolls.MATCH_MAX_ROWS
    private val maxCardsPerRow = ChoiceRolls.MATCH_CARDS_PER_ROW

    private val toMatch = ChoiceRolls.matchToMatch(plugin.configYml.getInt("rolls.match.to-match"))

    private val fillerRewards = source.rewards
        .asSequence()
        .filter { it !in rewards }
        .distinct()
        .shuffled()
        .toList()

    /*
    A losing reward may appear up to to-match - 1 times: enough to tease a set the
    player can't complete, never enough to be a second winner. With to-match at 2
    that means every loser is unique, since any repeat would be a winning pair.

    That also decides the card size, which is why there's nothing to configure: the
    card is dealt as large as the crate's own rewards can fill, up to the grid. The
    losers keep the room they have on a single-reward card; extra sets add cards.
     */
    private val maxCopiesPerFiller = toMatch - 1

    private val losingCards = run {
        val capacity = ChoiceRolls.matchLoserCapacity(toMatch = toMatch, rewards = rewards.size)
        val copies = fillerRewards.associateWithTo(mutableMapOf()) { 0 }
        val dealt = mutableListOf<Reward>()
        var next = copies.filterValues { it < maxCopiesPerFiller }.keys.randomOrNull()

        while (dealt.size < capacity && next != null) {
            copies[next] = copies.getValue(next) + 1
            dealt.add(next)
            next = copies.filterValues { it < maxCopiesPerFiller }.keys.randomOrNull()
        }

        dealt
    }

    private val cardCount = losingCards.size + rewards.size * toMatch

    private val revealTime = plugin.configYml.getInt("rolls.match.reveal-time")

    // If the player stops scratching, cards are scratched for them so the roll ends.
    private val autoScratchTime = plugin.configYml.getInt("rolls.match.auto-scratch").coerceAtLeast(1)

    // The set can't complete before this many scratches. Never more than the card
    // can hold, or the winner would have nowhere left to move to.
    private val minScratches = plugin.configYml.getInt("rolls.match.min-scratches")
        .coerceIn(minimumValue = toMatch, maximumValue = cardCount)

    private val cardItem = plugin.configYml.getSubsection("rolls.match.card").getConfigItem()

    // Cards are centred in the menu, in rows of at most maxCardsPerRow.
    private val cardRows = ((cardCount + maxCardsPerRow - 1) / maxCardsPerRow).coerceIn(
        minimumValue = 1,
        maximumValue = maxCardRows
    )

    private val slotsInUse = run {
        val perRow = List(cardRows) { row ->
            cardCount / cardRows + if (row < cardCount % cardRows) 1 else 0
        }

        perRow.flatMapIndexed { row, count ->
            List(count) { position -> row + 2 to (9 - count) / 2 + 1 + position }
        }
    }

    private val scratched = BooleanArray(cardCount)

    // The slots holding the winners, to-match per reward; the rest are dealt a filler each.
    private val winningSlots = (0 until cardCount).shuffled().take(rewards.size * toMatch).toMutableSet()

    private val card = run {
        val losers = losingCards.iterator()
        val winners = rewards.flatMap { winner -> List(toMatch) { winner } }.iterator()

        Array(cardCount) { index ->
            if (index in winningSlots) winners.next() else losers.next()
        }
    }

    private var scratchCount = 0
    private var timeSpentRevealing = 0
    private var ticksSinceScratch = 0

    private val gui = menu(cardRows + 2) {
        setMask(
            FillerMask(
                MaskItems(
                    Items.lookup(plugin.configYml.getString("rolls.match.filler.item"))
                ),
                *Array(cardRows + 2) { "111111111" }
            )
        )

        setTitle(
            plugin.configYml.getFormattedString("rolls.match.title")
                .replace(oldValue = "%crate%", newValue = source.name)
        )

        for ((index, position) in slotsInUse.withIndex()) {
            val (row, column) = position

            setSlot(
                row,
                column,
                slot(ItemStack(Material.AIR)) {
                    setUpdater { _, _, _ ->
                        if (scratched[index]) {
                            card[index].getDisplay(player, source)
                        } else {
                            cardItem
                        }
                    }

                    onLeftClick { _, _, _ ->
                        scratch(index)
                    }
                }
            )
        }

        onClose { _, _ ->
            openingPlayers.remove(player)
        }
    }

    private fun scratch(index: Int) {
        if (hasMatched() || scratched[index]) {
            return
        }

        if (isTooEarlyToWin(index)) {
            moveWinnerElsewhere(index)
        }

        scratched[index] = true
        scratchCount++
        ticksSinceScratch = 0

        when {
            hasMatched() -> {
                scratched.fill(true)

                player.playSound(player.location, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, WIN_PITCH)
            }

            index !in winningSlots -> {
                player.playSound(player.location, Sound.BLOCK_STONE_BUTTON_CLICK_ON, 1.0f, 1.0f)
            }

            setProgressAt(index) == toMatch -> {
                player.playSound(player.location, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f)
            }

            else -> {
                player.playSound(
                    player.location,
                    Sound.BLOCK_NOTE_BLOCK_BELL,
                    1.0f,
                    (BASE_SET_PITCH + SET_PITCH_RANGE * setProgressAt(index) / toMatch).toFloat()
                )
            }
        }

        gui.refresh(player)
    }

    private fun setProgressAt(index: Int): Int =
        ChoiceRolls.setProgress(found = scratchedCopiesOf(card[index]), toMatch = toMatch)

    private fun scratchedCopiesOf(winner: Reward): Int =
        winningSlots.count { scratched[it] && card[it] == winner }

    private fun isTooEarlyToWin(index: Int): Boolean =
        scratchCount + 1 < minScratches &&
            index in winningSlots &&
            ChoiceRolls.setProgress(found = scratchedCopiesOf(card[index]) + 1, toMatch = toMatch) == toMatch

    private fun moveWinnerElsewhere(index: Int) {
        val destination = scratched.indices
            .filter { it != index && !scratched[it] && it !in winningSlots }
            .randomOrNull()

        if (destination != null) {
            card[index] = card[destination].also { card[destination] = card[index] }

            winningSlots.remove(index)
            winningSlots.add(destination)
        }
    }

    private fun hasMatched(): Boolean = winningSlots.all { scratched[it] }

    override fun roll() {
        gui.open(player)
    }

    override fun tick(tick: Int) {
        if (hasMatched()) {
            timeSpentRevealing++
            return
        }

        ticksSinceScratch++

        if (ticksSinceScratch >= autoScratchTime) {
            scratched.indices
                .filter { !scratched[it] }
                .randomOrNull()
                ?.let { scratch(it) }
        }
    }

    override fun shouldContinueTicking(tick: Int): Boolean = !hasMatched() || timeSpentRevealing <= revealTime

    override fun onFinish() {
        player.closeInventory()
    }

    class Factory(private val plugin: EcoPlugin) : RollFactory<RollMatch>("match") {
        override val isGuiRoll = true

        override val maxRewards: Int
            get() = ChoiceRolls.matchCapacity(ChoiceRolls.matchToMatch(plugin.configYml.getInt("rolls.match.to-match")))

        override fun create(options: RollOptions): RollMatch = RollMatch(options)
    }
}
