package wiki.ecohub.ecocrates.envoys.ui

import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySession
import net.kyori.adventure.bossbar.BossBar
import wiki.ecohub.ui.text.formatClock

private const val TICKS_PER_SECOND = 20L

/**
 * A category's session bossbar. Shown to every online player for the duration of that
 * category's active session; cleared when the session ends for any reason.
 *
 * The name template supports its own small set of hand-rolled placeholders (not
 * PlaceholderAPI, so the bar works with or without PAPI installed) - %envoy_category%,
 * %envoy_remaining_crates%, %envoy_total_crates%, %envoy_remaining_time%,
 * %envoy_remaining_seconds%. If `name` is omitted, the category's display name is used as-is,
 * matching Boosters' own bossbar.name fallback.
 */
class EnvoyBossBar(
    private val nameTemplate: String?,
    val color: BossBar.Color,
    val style: BossBar.Overlay
) {
    /**
     * Renders the bar's current title for a still-running session. Recomputed on every
     * refresh so the crate counts and countdown stay live.
     */
    fun getName(category: EnvoyCategory, session: EnvoySession): String {
        val template = nameTemplate ?: return category.name

        return template
            .replace(oldValue = "%envoy_category%", newValue = category.name)
            .replace(oldValue = "%envoy_remaining_crates%", newValue = session.spawns.size.toString())
            .replace(oldValue = "%envoy_total_crates%", newValue = session.totalSpawned.toString())
            .replace(
                oldValue = "%envoy_remaining_time%",
                newValue = formatClock(session.ticksRemaining / TICKS_PER_SECOND, hours = false)
            )
            .replace(
                oldValue = "%envoy_remaining_seconds%",
                newValue = (session.ticksRemaining / 20).coerceAtLeast(0).toString()
            )
    }

    /** Progress from 1.0 (just started) down to 0.0 (about to end). */
    fun getProgress(category: EnvoyCategory, session: EnvoySession): Double {
        val duration = category.duration.coerceAtLeast(1)
        return (session.ticksRemaining.toDouble() / duration).coerceIn(minimumValue = 0.0, maximumValue = 1.0)
    }
}
