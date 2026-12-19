package wiki.ecohub.ecocrates.rewards.ui

import wiki.ecohub.core.plugin.EcoPlugin
import java.util.Locale

/** Formats a percentage chance to the `chance-decimal-places` set in config.yml. */
class ChanceFormat(private val plugin: EcoPlugin) {
    fun format(chance: Double): String {
        val places = plugin.configYml.getInt("chance-decimal-places").coerceAtLeast(0)
        return String.format(Locale.ROOT, "%.${places}f", chance)
    }
}
