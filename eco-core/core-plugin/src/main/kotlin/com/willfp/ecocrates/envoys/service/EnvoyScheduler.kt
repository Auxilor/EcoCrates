package com.willfp.ecocrates.envoys.service

import com.willfp.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.core.plugin.EcoPlugin
import java.time.LocalTime

/**
 * Checks every category's schedule and starts one if it's due.
 *
 * Only one session can run at a time, so a scheduled start while another
 * session is live is simply skipped - it is not queued, and it does not
 * cancel the running session.
 */
class EnvoyScheduler(
    private val plugin: EcoPlugin,
    private val sessions: EnvoySessions,
    private val categories: () -> Collection<EnvoyCategory>
) {
    fun check() {
        if (sessions.isActive()) {
            return
        }

        val now = LocalTime.now()

        for (category in categories()) {
            if (!category.schedule.isEnabled) {
                continue
            }

            val due = category.schedule.isDueAt(
                now,
                sessions.lastStartTime(category.id),
                sessions.lastStartTicks(category.id)
            )

            if (!due) {
                continue
            }

            sessions.start(category) { started ->
                if (started) {
                    plugin.logger.info("Started scheduled envoy '${category.id}'.")
                }
            }

            // One start per check, at most.
            return
        }
    }
}
