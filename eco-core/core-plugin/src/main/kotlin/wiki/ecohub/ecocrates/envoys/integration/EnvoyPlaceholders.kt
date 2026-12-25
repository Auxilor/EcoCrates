package wiki.ecohub.ecocrates.envoys.integration

import wiki.ecohub.ecocrates.core.placeholders.PlaceholderSource
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder
import wiki.ecohub.ui.text.formatClock

private const val TICKS_PER_SECOND = 20L

/** The `envoy_active_*` placeholders for the running envoy, and `envoy_<id>_*` for every loaded envoy. */
class EnvoyPlaceholders(
    private val sessions: EnvoySessions,
    private val categories: () -> Collection<EnvoyCategory>
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> {
        val none = { plugin.langYml.getFormattedString("messages.envoy-placeholder-none") }

        return activePlaceholders(plugin, none) + categories().flatMap { categoryPlaceholders(plugin, it, none) }
    }

    private fun activePlaceholders(plugin: EcoPlugin, none: () -> String): List<Placeholder> = listOf(
        PlayerlessPlaceholder(plugin, "envoy_active_name") {
            sessions.active?.run { category.name } ?: none()
        },
        PlayerlessPlaceholder(plugin, "envoy_active_id") {
            sessions.active?.run { category.id }.orEmpty()
        },
        PlayerlessPlaceholder(plugin, "envoy_active") {
            if (sessions.isActive()) "true" else "false"
        },
        PlayerlessPlaceholder(plugin, "envoy_active_remaining_crates") {
            sessions.remaining().toString()
        },
        PlayerlessPlaceholder(plugin, "envoy_active_total_crates") {
            (sessions.active?.totalSpawned ?: 0).toString()
        },
        PlayerlessPlaceholder(plugin, "envoy_active_collected_crates") {
            (sessions.active?.collectedCount ?: 0).toString()
        },
        PlayerlessPlaceholder(plugin, "envoy_active_remaining_time") {
            sessions.active?.let { formatClock(it.ticksRemaining / TICKS_PER_SECOND) } ?: none()
        },
        PlayerlessPlaceholder(plugin, "envoy_active_remaining_seconds") {
            ((sessions.active?.ticksRemaining ?: 0) / TICKS_PER_SECOND).coerceAtLeast(0).toString()
        },
        PlayerlessPlaceholder(plugin, "envoy_active_top_collector") {
            sessions.active?.topCollector?.let { PlayerUtils.getSavedDisplayName(it) } ?: none()
        },
        PlayerlessPlaceholder(plugin, "envoy_active_top_collector_amount") {
            (sessions.active?.topCollectorAmount ?: 0).toString()
        },
        PlayerPlaceholder(plugin, "envoy_active_collected") { player ->
            (sessions.active?.collectionsFor(player) ?: 0).toString()
        }
    )

    private fun categoryPlaceholders(
        plugin: EcoPlugin,
        category: EnvoyCategory,
        none: () -> String
    ): List<Placeholder> =
        listOf(
            PlayerlessPlaceholder(plugin, "envoy_${category.id}_time_to_start") {
                sessions.timers.ticksUntilStart(category)?.let { formatClock(it / TICKS_PER_SECOND) } ?: none()
            },
            PlayerlessPlaceholder(plugin, "envoy_${category.id}_seconds_to_start") {
                ((sessions.timers.ticksUntilStart(category) ?: 0) / TICKS_PER_SECOND).coerceAtLeast(0).toString()
            },
            PlayerlessPlaceholder(plugin, "envoy_${category.id}_name") {
                category.name
            }
        )
}
