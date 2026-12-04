package com.willfp.ecocrates.crates.service

import wiki.ecohub.config.Config
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.ui.placeholder.type.StaticPlaceholder

/**
 * Unified reroll configuration for a crate, resolving both the legacy
 * `can-reroll: true` option and the new `rerolls:` block into one model.
 */
class RerollProfile(
    val enabled: Boolean,
    val maxRerolls: Int,
    private val priceConfig: Config?
) {
    /**
     * Builds the price for a given reroll number, injecting `%reroll%`
     * (1-based) so the price can scale, e.g. `"%reroll%*2"`.
     * Legacy crates have no price config and are free.
     */
    fun priceFor(rerollNumber: Int): ConfiguredPrice {
        val cfg = priceConfig ?: return ConfiguredPrice.FREE
        // Clone so simultaneous rerolls by different players don't clobber
        // each other's injected %reroll% value on the shared crate config.
        val injected = cfg.clone()
        injected.injectPlaceholders(StaticPlaceholder("reroll") { rerollNumber.toString() })
        return ConfiguredPrice.create(injected) ?: ConfiguredPrice.FREE
    }
}
