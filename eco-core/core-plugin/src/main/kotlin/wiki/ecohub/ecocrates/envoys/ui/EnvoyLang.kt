package wiki.ecohub.ecocrates.envoys.ui

import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyRarity

/**
 * Fills the envoy placeholders in a language file message.
 *
 * These are deliberately the same names the rarity's open-effects chain
 * injects as NamedValues, so `%envoy_rarity%` means the same thing
 * in the language file as it does in an effect config.
 *
 * Placeholders whose source is null are left untouched rather than blanked,
 * so a message using %envoy_rarity% in a category-only context is obvious
 * in game instead of silently becoming an empty string.
 *
 * A rarity always knows its category, so this fills in even when the
 * caller only had a rarity to hand.
 */
internal fun String.withEnvoyPlaceholders(
    category: EnvoyCategory? = null,
    rarity: EnvoyRarity? = null
): String {
    var result = this

    if (category != null) {
        result = result.replace(oldValue = "%envoy_category%", newValue = category.name)
    }

    if (rarity != null) {
        result = result.replace(oldValue = "%envoy_rarity%", newValue = rarity.displayName)

        if (category == null) {
            result = result.replace(oldValue = "%envoy_category%", newValue = rarity.categoryName)
        }
    }

    return result
}
