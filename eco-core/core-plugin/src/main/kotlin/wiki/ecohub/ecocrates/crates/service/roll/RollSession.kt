package wiki.ecohub.ecocrates.crates.service.roll

import wiki.ecohub.ecocrates.crates.service.open.ActiveRolls
import wiki.ecohub.ecocrates.crates.service.open.OpenSessions
import wiki.ecohub.ecocrates.crates.service.open.OpeningPlayers
import wiki.ecohub.ecocrates.rewards.service.PendingRewards
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.atomic.AtomicBoolean
import java.util.logging.Level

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
     * Ticks [roll] until it finishes. A tick that throws cancels the roll: Bukkit doesn't cancel
     * repeating tasks that throw, so without this the tick counter would never advance and the
     * roll would repeat the same tick (and its effects) forever.
     *
     * The rewards of a player who leaves are queued: on Folia the player still counts as online here.
     *
     * @param roll The roll to run.
     * @param onFinalize Runs after the roll has finished and the player is no
     * longer marked as opening. `forced` is true if the roll was aborted by an
     * error rather than completing normally.
     */
    fun start(roll: Roll, onFinalize: (roll: Roll, forced: Boolean) -> Unit) {
        val player = roll.player
        val running = RunningRoll(roll, onFinalize)

        val rollTask = plugin.scheduler.onEntity(player)
            .onRetired { running.finish(forced = true, queueForLater = true) }
            .runTimer({ task ->
                running.tick()?.let { forced ->
                    task.cancel()
                    running.finish(forced)
                }
            }, 1, 1)

        if (!running.hasFinalized) {
            activeRolls.register(player) { queueForLater ->
                rollTask.cancel()
                running.finish(true, queueForLater)
            }

            openingPlayers.add(player)

            runCatching { roll.roll() }.onFailure { error ->
                plugin.logger.log(Level.WARNING, "Error while starting roll for ${player.name}, cancelling", error)

                rollTask.cancel()
                running.finish(true)
            }
        }
    }

    private inner class RunningRoll(
        private val roll: Roll,
        private val onFinalize: (roll: Roll, forced: Boolean) -> Unit
    ) {
        private val player = roll.player
        private val finalized = AtomicBoolean(false)
        private var tick = 0

        val hasFinalized: Boolean
            get() = finalized.get()

        /** Advances the roll one tick. @return Null to keep going, else whether the roll was forced to stop. */
        fun tick(): Boolean? {
            val ticked = runCatching { roll.tick(tick) }
                .onFailure {
                    plugin.logger.log(Level.WARNING, "Error while ticking roll for ${player.name}, cancelling", it)
                }
                .isSuccess

            if (ticked) {
                tick++
            }

            val finished = !ticked || !roll.shouldContinueTicking(tick) || !openingPlayers.isOpening(player)

            return if (finished) !ticked else null
        }

        fun finish(forced: Boolean, queueForLater: Boolean = false) {
            if (finalized.compareAndSet(false, true)) {
                activeRolls.unregister(player)

                runCatching { roll.onFinish() }
                    .onFailure { plugin.logger.log(Level.WARNING, "Error while finishing roll for ${player.name}", it) }

                openingPlayers.remove(player)

                if (queueForLater) {
                    queueOwedRewardsOfOpen(roll)
                } else {
                    onFinalize(roll, forced)
                }
            }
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
