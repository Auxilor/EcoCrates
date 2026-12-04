package com.willfp.ecocrates.crates.service.roll

import com.willfp.ecocrates.crates.service.open.ActiveRolls
import com.willfp.ecocrates.crates.service.open.OpenSessions
import com.willfp.ecocrates.crates.service.open.OpeningPlayers
import com.willfp.ecocrates.rewards.service.PendingRewards
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Drives a roll from start to finish: marks the player as opening, ticks the
 * roll every tick, and finalizes exactly once - when the roll says it's done,
 * when the player stops opening (e.g. quits), or when starting or a tick throws.
 */
class RollSession(
    private val plugin: EcoPlugin,
    private val activeRolls: ActiveRolls,
    private val sessions: OpenSessions,
    private val openingPlayers: OpeningPlayers,
    private val pendingRewards: PendingRewards
) {
    /**
     * @param onFinalize Runs after the roll has finished and the player is no
     * longer marked as opening. `forced` is true if the roll was aborted by an
     * error rather than completing normally.
     */
    fun start(roll: Roll, onFinalize: (roll: Roll, forced: Boolean) -> Unit) {
        val player = roll.player
        var tick = 0
        val hasFinalized = AtomicBoolean(false)

        fun finalizeRoll(forced: Boolean, queueForLater: Boolean = false) {
            if (!hasFinalized.compareAndSet(false, true)) {
                return
            }

            activeRolls.unregister(player)

            try {
                roll.onFinish()
            } catch (e: Exception) {
                plugin.logger.warning("Error while finishing roll for ${player.name}")
                e.printStackTrace()
            }

            openingPlayers.remove(player)

            if (queueForLater) {
                queueOwedRewardsOfOpen(roll)
                return
            }

            onFinalize(roll, forced)
        }

        val rollTask = plugin.scheduler.on(player)
            .onRetired { finalizeRoll(false) }
            .runTimer({ task ->
                try {
                    roll.tick(tick)
                } catch (e: Exception) {
                    /*
                    Bukkit doesn't cancel repeating tasks that throw, so without this the
                    tick counter would never advance and the roll would repeat the same
                    tick (and its effects) forever.
                     */
                    plugin.logger.warning("Error while ticking roll for ${player.name}, cancelling")
                    e.printStackTrace()

                    task.cancel()
                    finalizeRoll(true)
                    return@runTimer
                }

                tick++

                if (!roll.shouldContinueTicking(tick) || !openingPlayers.isOpening(player)) {
                    task.cancel()
                    finalizeRoll(false)
                }
            }, 1, 1)

        if (hasFinalized.get()) {
            return
        }

        activeRolls.register(player) { queueForLater ->
            rollTask.cancel()
            finalizeRoll(true, queueForLater)
        }

        openingPlayers.add(player)

        try {
            roll.roll()
        } catch (e: Exception) {
            plugin.logger.warning("Error while starting roll for ${player.name}, cancelling")
            e.printStackTrace()

            rollTask.cancel()
            finalizeRoll(true)
        }
    }

    private fun queueOwedRewardsOfOpen(roll: Roll) {
        val session = sessions.get(roll.player)?.takeIf { it.activeRoll === roll }

        if (session != null) {
            session.finishAll(true)
        } else {
            pendingRewards.queue(roll.player, roll.source, roll.reward)
        }
    }
}
