package wiki.ecohub.ecocrates.envoys.service

import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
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
    /**
     * One start per check, at most.
     */
    fun check() {
        val now = LocalTime.now()
        val due = if (sessions.isActive()) {
            null
        } else {
            categories().firstOrNull { category ->
                category.schedule.isEnabled && category.schedule.isDueAt(
                    now,
                    sessions.timers.lastStartTime(category.id),
                    sessions.timers.lastStartTicks(category.id)
                )
            }
        }

        due?.let { category ->
            sessions.start(category) { started ->
                if (started) {
                    plugin.logger.info("Started scheduled envoy '${category.id}'.")
                }
            }
        }
    }
}
