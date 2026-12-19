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
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.mask.FillerMask
import wiki.ecohub.modules.menus.slot.mask.MaskItems

private const val SPIN_VOLUME = 0.9f
private const val WIN_VOLUME = 0.8f
private const val WIN_PITCH = 1.4f

/**
 * Spins five reels that stop in turn, left to right. With several rewards there is
 * one payline per reward: the middle reel row first, then the rows above and below it.
 * Each payline ends showing its reward on every reel.
 */
class RollSlotMachine private constructor(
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

    private val reelRows = listOf(2, 3, 4)
    private val middleRow = 3
    private val paylineRewards = GuiRollLayout.paylineRows(rewards.size).zip(rewards).toMap()

    private val symbolCount = plugin.configYml.getInt("rolls.slot_machine.symbols")
    private val spinTicks = plugin.configYml.getInt("rolls.slot_machine.spin-ticks")
    private val reelStopDelay = plugin.configYml.getInt("rolls.slot_machine.reel-stop-delay")
    private val spinInterval = plugin.configYml.getInt("rolls.slot_machine.spin-interval")
    private val startPitch = plugin.configYml.getDouble("rolls.slot_machine.start-pitch")
    private val pitchStep = plugin.configYml.getDouble("rolls.slot_machine.pitch-step")
    private val holdTicks = plugin.configYml.getInt("rolls.slot_machine.hold-ticks")

    // Fixed five-column slot reel layout.
    private val reelColumns = listOf(3, 4, 5, 6, 7)

    private val reelStrips = reelColumns.map {
        source.getRandomRewards(player, symbolCount)
    }

    private val offsets = IntArray(reelColumns.size)
    private val reelStopped = BooleanArray(reelColumns.size)
    private var ticksElapsed = 0
    private var ticksSinceSpin = 0
    private var allStoppedTick = -1

    private val gui = menu(5) {
        setMask(
            FillerMask(
                MaskItems(
                    Items.lookup(plugin.configYml.getString("rolls.slot_machine.filler.item")),
                    Items.lookup(plugin.configYml.getString("rolls.slot_machine.selector.item"))
                ),
                "111111111",
                "110000011",
                "110000011",
                "110000011",
                "111111111",
            )
        )

        setTitle(source.name)

        for ((index, column) in reelColumns.withIndex()) {
            for (row in reelRows) {
                setSlot(
                    row,
                    column,
                    slot(ItemStack(Material.AIR)) {
                        setUpdater { _, _, _ ->
                            if (reelStopped[index] && row in paylineRewards) {
                                paylineRewards.getValue(row).getDisplay(player, source)
                            } else {
                                val strip = reelStrips[index]
                                val rowOffset = row - middleRow
                                strip[(offsets[index] + rowOffset).mod(strip.size)].getDisplay(player, source)
                            }
                        }
                    }
                )
            }
        }

        onClose { _, _ ->
            openingPlayers.remove(player)
        }
    }

    override fun roll() {
        gui.open(player)
    }

    override fun tick(tick: Int) {
        ticksElapsed++

        if (allStoppedTick >= 0) {
            return
        }

        ticksSinceSpin++

        if (ticksSinceSpin >= spinInterval) {
            ticksSinceSpin = 0

            for (index in reelColumns.indices) {
                if (reelStopped[index]) {
                    continue
                }

                offsets[index]++

                val reelStopTick = spinTicks + index * reelStopDelay
                if (ticksElapsed >= reelStopTick) {
                    reelStopped[index] = true
                }
            }

            gui.refresh(player)

            val stoppedCount = reelStopped.count { it }
            val pitch = (startPitch + pitchStep * stoppedCount).toFloat()
            player.playSound(player.location, Sound.BLOCK_STONE_BUTTON_CLICK_ON, SPIN_VOLUME, pitch)

            if (reelStopped.all { it }) {
                allStoppedTick = ticksElapsed
                player.playSound(player.location, Sound.ENTITY_PLAYER_LEVELUP, WIN_VOLUME, WIN_PITCH)
            }
        }
    }

    override fun shouldContinueTicking(tick: Int): Boolean {
        if (allStoppedTick < 0) {
            return true
        }

        return ticksElapsed < allStoppedTick + holdTicks
    }

    override fun onFinish() {
        player.closeInventory()
    }

    object Factory : RollFactory<RollSlotMachine>("slot_machine") {
        override val isGuiRoll = true

        override val maxRewards = GuiRollLayout.slotMachineCapacity

        override fun create(options: RollOptions): RollSlotMachine = RollSlotMachine(options)
    }
}

