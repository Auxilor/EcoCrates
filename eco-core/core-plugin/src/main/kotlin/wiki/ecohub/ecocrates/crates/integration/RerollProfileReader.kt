package wiki.ecohub.ecocrates.crates.integration

import wiki.ecohub.ecocrates.crates.service.RerollProfile
import wiki.ecohub.config.Config

/**
 * Reads a crate's `rerolls` section, or its deprecated `can-reroll` option.
 *
 * Legacy path: `can-reroll` gives one free reroll, and is deprecated.
 */
fun readRerollProfile(config: Config, onDeprecated: () -> Unit): RerollProfile = when {
    config.has("rerolls") -> {
        val rerolls = config.getSubsection("rerolls")
        RerollProfile(
            enabled = rerolls.getBool("enabled"),
            maxRerolls = rerolls.getInt("max-rerolls"),
            priceConfig = rerolls.getSubsectionOrNull("price")
        )
    }

    config.getBool("can-reroll") -> {
        onDeprecated()
        RerollProfile(enabled = true, maxRerolls = 1, priceConfig = null)
    }

    else -> {
        RerollProfile(enabled = false, maxRerolls = 0, priceConfig = null)
    }
}
