package wiki.ecohub.ecocrates.envoys.service.session

import wiki.ecohub.ecocrates.core.lifecycle.Tickable
import wiki.ecohub.ecocrates.envoys.service.EnvoyScheduler
import wiki.ecohub.ecocrates.envoys.service.compass.EnvoyCompasses

private const val TICKS_PER_SECOND = 20

/**
 * The single repeating task behind envoys: it advances the active session
 * (visuals + countdown) and, once a second, checks whether any category is
 * due to auto-start.
 *
 * [displays] The boss bar and compass refreshes, run each tick with the tick number.
 */
class EnvoyTicker(
    private val sessions: EnvoySessions,
    private val compasses: EnvoyCompasses,
    private val scheduler: EnvoyScheduler,
    private val displays: List<(Int) -> Unit>
) : Tickable {
    @Volatile
    private var tick = 0

    override val tickInterval: Long = 1

    /**
     * Schedules only have minute resolution, so checking once a
     * second is plenty and keeps the per-tick cost near zero.
     */
    override fun tick() {
        sessions.tick(tick)
        compasses.tickCountdown()
        displays.forEach { it(tick) }

        if (tick % TICKS_PER_SECOND == 0) {
            scheduler.check()
        }

        tick++
    }
}
