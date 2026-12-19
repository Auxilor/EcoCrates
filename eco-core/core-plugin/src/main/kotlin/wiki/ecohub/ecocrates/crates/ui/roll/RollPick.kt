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
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.menus.helper.getConfigItem
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.mask.FillerMask
import wiki.ecohub.modules.menus.slot.mask.MaskItems

private const val WIN_PITCH = 1.4f
private const val TICK_VOLUME = 0.7f
private const val OPEN_PITCH = 0.8f
private const val TICK_SOUND_INTERVAL = 10

/**
 * A row of boxes: the player picks one box per reward, and each picked box reveals the next reward
 * in the order picked. The boxes the player didn't pick then open to show near misses.
 */
class RollPick private constructor(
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

    private val boxCount = ChoiceRolls.pickBoxes(
        configured = plugin.configYml.getInt("rolls.pick.boxes"),
        rewards = rewards.size
    )

    private val revealTime = plugin.configYml.getInt("rolls.pick.reveal-time")

    // How long the picked boxes are shown on their own before the other boxes open.
    private val soloRevealTime = plugin.configYml.getInt("rolls.pick.solo-reveal-time")

    // If the player doesn't pick every box, the rest are chosen for them so the roll can't hang.
    private val autoPickTime = plugin.configYml.getInt("rolls.pick.auto-pick")

    private val boxItem = plugin.configYml.getSubsection("rolls.pick.box").getConfigItem()

    // What the boxes the player didn't choose turn out to have been holding.
    private val nearMisses = source.getRandomRewards(player, boxCount)

    private val slotColumns = List(boxCount) { (9 - boxCount) / 2 + 1 + it }

    private val revealedRewardIndex = IntArray(boxCount) { UNPICKED }
    private var picksMade = 0
    private var timeSpentRevealing = 0
    private var hasOpenedOthers = false

    private val gui = menu(3) {
        setMask(
            FillerMask(
                MaskItems(
                    Items.lookup(plugin.configYml.getString("rolls.pick.filler.item"))
                ),
                "111111111",
                "111111111",
                "111111111"
            )
        )

        setTitle(
            plugin.configYml.getFormattedString("rolls.pick.title")
                .replace(oldValue = "%crate%", newValue = source.name)
        )

        for ((index, column) in slotColumns.withIndex()) {
            setSlot(
                2,
                column,
                slot(ItemStack(Material.AIR)) {
                    setUpdater { _, _, _ ->
                        when {
                            revealedRewardIndex[index] != UNPICKED ->
                                rewards[revealedRewardIndex[index]].getDisplay(player, source)
                            !hasOpenedOthers -> boxItem
                            else -> nearMisses[index].getDisplay(player, source)
                        }
                    }

                    onLeftClick { _, _, _ ->
                        pick(index)
                    }
                }
            )
        }

        onClose { _, _ ->
            openingPlayers.remove(player)
        }
    }

    private fun hasPickedAll(): Boolean = picksMade >= rewards.size

    private fun pick(index: Int) {
        if (hasPickedAll() || revealedRewardIndex[index] != UNPICKED) {
            return
        }

        revealedRewardIndex[index] = picksMade
        picksMade++
        gui.refresh(player)

        player.playSound(player.location, Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f)
        player.playSound(player.location, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, WIN_PITCH)
    }

    override fun roll() {
        gui.open(player)
    }

    override fun tick(tick: Int) {
        if (hasPickedAll()) {
            timeSpentRevealing++

            if (!hasOpenedOthers && timeSpentRevealing >= soloRevealTime) {
                hasOpenedOthers = true
                gui.refresh(player)

                player.playSound(player.location, Sound.BLOCK_CHEST_OPEN, TICK_VOLUME, OPEN_PITCH)
            }

            return
        }

        if (tick >= autoPickTime) {
            while (!hasPickedAll()) {
                pick(slotColumns.indices.filter { revealedRewardIndex[it] == UNPICKED }.random())
            }
            return
        }

        if (tick % TICK_SOUND_INTERVAL == 0) {
            player.playSound(player.location, Sound.BLOCK_NOTE_BLOCK_HAT, TICK_VOLUME, 1.0f)
        }
    }

    override fun shouldContinueTicking(tick: Int): Boolean =
        !hasPickedAll() || timeSpentRevealing <= soloRevealTime + revealTime

    override fun onFinish() {
        player.closeInventory()
    }

    private companion object {
        const val UNPICKED = -1
    }

    object Factory : RollFactory<RollPick>("pick") {
        override val isGuiRoll = true

        override val maxRewards = ChoiceRolls.PICK_MAX_REWARDS

        override fun create(options: RollOptions): RollPick = RollPick(options)
    }
}
