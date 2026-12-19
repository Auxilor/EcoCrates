package wiki.ecohub.ecocrates.crates.integration

import wiki.ecohub.ecocrates.core.placeholders.PlaceholderSource
import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.getOpens
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecocrates_<crate>_keys%`, `_opens`, `_last_winner` and `_last_reward` for every loaded crate. */
class CratePlaceholders(private val crates: () -> Collection<Crate>) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> {
        val noLastWinner = { plugin.langYml.getFormattedString("messages.last-winner-none") }

        return crates().flatMap { crate ->
            listOf(
                PlayerPlaceholder(plugin, "${crate.id}_keys") { crate.sharedKey.getVirtualKeys(it).toString() },
                PlayerPlaceholder(plugin, "${crate.id}_opens") { crate.getOpens(it).toString() },
                PlayerlessPlaceholder(plugin, "${crate.id}_last_winner") {
                    crate.lastWinner?.let { PlayerUtils.getSavedDisplayName(it) } ?: noLastWinner()
                },
                PlayerlessPlaceholder(plugin, "${crate.id}_last_reward") { crate.lastReward?.name ?: noLastWinner() }
            )
        }
    }
}
