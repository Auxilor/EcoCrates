package com.willfp.ecocrates.envoys.service.session

import com.willfp.ecocrates.core.lifecycle.Tickable
import com.willfp.ecocrates.envoys.service.EnvoyScheduler
import com.willfp.ecocrates.envoys.service.compass.EnvoyCompasses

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

    override fun tick() {
        sessions.tick(tick)
        compasses.tickCountdown()
        displays.forEach { it(tick) }

        // Schedules only have minute resolution, so checking once a
        // second is plenty and keeps the per-tick cost near zero.
        if (tick % 20 == 0) {
            scheduler.check()
        }

        tick++
    }
}
