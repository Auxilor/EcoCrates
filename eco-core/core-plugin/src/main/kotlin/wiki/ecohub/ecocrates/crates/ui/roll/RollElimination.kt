package wiki.ecohub.ecocrates.crates.ui.roll

import wiki.ecohub.ecocrates.crates.model.roll.GuiRollLayout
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

/**
 * Shows a row of candidates and knocks them out one by one until only the winners remain.
 * With several rewards, each remaining candidate shows its own reward.
 */
class RollElimination private constructor(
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

    // Seven is the widest row that still leaves a border of filler either side.
    private val candidateCount = GuiRollLayout.eliminationCandidates(
        configured = plugin.configYml.getInt("rolls.elimination.candidates"),
        rewards = rewards.size
    )

    private val interval = plugin.configYml.getInt("rolls.elimination.interval").coerceAtLeast(1)
    private val revealTime = plugin.configYml.getInt("rolls.elimination.reveal-time")

    private val eliminatedItem = plugin.configYml.getSubsection("rolls.elimination.eliminated").getConfigItem()

    // The winners are hidden among fillers, and everything except them is knocked out one by one.
    private val order = RingItems.order(itemCount = candidateCount, rewards = rewards.size)

    private val candidates = source.getRandomRewards(player, candidateCount - rewards.size)
        .iterator()
        .let { fillers -> order.map { if (it == RingItems.FILLER) fillers.next() else rewards[it] } }

    private val slotColumns = List(candidateCount) { (9 - candidateCount) / 2 + 1 + it }

    private val eliminated = BooleanArray(candidateCount)

    private var ticksSinceElimination = 0
    private var timeSpentRevealing = 0

    private val gui = menu(3) {
        setMask(
            FillerMask(
                MaskItems(
                    Items.lookup(plugin.configYml.getString("rolls.elimination.filler.item"))
                ),
                "111111111",
                "111111111",
                "111111111"
            )
        )

        setTitle(source.name)

        for ((index, column) in slotColumns.withIndex()) {
            setSlot(
                2,
                column,
                slot(ItemStack(Material.AIR)) {
                    setUpdater { _, _, _ ->
                        if (eliminated[index]) {
                            eliminatedItem
                        } else {
                            candidates[index].getDisplay(player, source)
                        }
                    }
                }
            )
        }

        onClose { _, _ ->
            openingPlayers.remove(player)
        }
    }

    override fun roll() {
        gui.open(player)
    }

    override fun tick(tick: Int) {
        if (areOnlyWinnersLeft()) {
            timeSpentRevealing++
        } else if (++ticksSinceElimination >= interval) {
            ticksSinceElimination = 0
            eliminateOne()
        }
    }

    private fun eliminateOne() {
        val victim = candidates.indices
            .filter { order[it] == RingItems.FILLER && !eliminated[it] }
            .randomOrNull()

        if (victim != null) {
            eliminated[victim] = true
            gui.refresh(player)

            if (areOnlyWinnersLeft()) {
                player.playSound(player.location, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, WIN_PITCH)
            } else {
                player.playSound(player.location, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.0f)
            }
        }
    }

    private fun areOnlyWinnersLeft(): Boolean = eliminated.count { !it } <= rewards.size

    override fun shouldContinueTicking(tick: Int): Boolean = !areOnlyWinnersLeft() || timeSpentRevealing <= revealTime

    override fun onFinish() {
        player.closeInventory()
    }

    class Factory(private val plugin: EcoPlugin) : RollFactory<RollElimination>("elimination") {
        override val isGuiRoll = true

        override val maxRewards: Int
            get() = GuiRollLayout.eliminationCapacity(plugin.configYml.getInt("rolls.elimination.candidates"))

        override fun create(options: RollOptions): RollElimination = RollElimination(options)
    }
}
