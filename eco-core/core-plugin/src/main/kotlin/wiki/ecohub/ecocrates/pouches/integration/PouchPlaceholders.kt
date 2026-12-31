package wiki.ecohub.ecocrates.pouches.integration

import wiki.ecohub.ecocrates.core.placeholders.PlaceholderSource
import wiki.ecohub.ecocrates.pouches.service.Pouch
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder

/** `%ecocrates_pouch_<pouch>_opens%` for every loaded pouch. */
class PouchPlaceholders(private val pouches: () -> Collection<Pouch>) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = pouches().map { pouch ->
        PlayerPlaceholder(plugin, "pouch_${pouch.id}_opens") { pouch.getOpens(it).toString() }
    }
}
