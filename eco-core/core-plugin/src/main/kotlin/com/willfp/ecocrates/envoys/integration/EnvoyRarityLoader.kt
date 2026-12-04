package com.willfp.ecocrates.envoys.integration

import com.willfp.ecocrates.envoys.service.EnvoyRarity
import com.willfp.ecocrates.envoys.service.RarityCompass
import com.willfp.ecocrates.envoys.service.RarityDrop
import com.willfp.ecocrates.envoys.service.RarityHologram
import com.willfp.ecocrates.envoys.service.RarityItemDisplay
import com.willfp.ecocrates.envoys.service.RarityLook
import com.willfp.ecocrates.envoys.ui.EnvoyFireworks
import com.willfp.ecocrates.rewards.service.Reward
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.effect.Effects

/** Reads one entry of an envoy's `rarities` list. */
class EnvoyRarityLoader(
    private val plugin: EcoPlugin,
    private val findReward: (String) -> Reward?
) {
    fun load(categoryId: String, categoryName: String, config: Config): EnvoyRarity {
        val id = config.getString("id")
        val rewards = config.getStrings("rewards").mapNotNull { findReward(it) }

        if (rewards.isEmpty()) {
            plugin.logger.warning(
                "Envoy '$categoryId' rarity '$id' has no valid rewards - " +
                    "crates of this rarity will not be able to give anything."
            )
        }

        return EnvoyRarity(
            categoryId = categoryId,
            categoryName = categoryName,
            id = id,
            drop = RarityDrop(
                displayName = config.getFormattedString("display_name"),
                weight = config.getDouble("weight"),
                collectionCooldown = config.getInt("collection_cooldown"),
                rewards = rewards,
                openEffects = Effects.compileChain(
                    config.getSubsections("open-effects"),
                    NormalExecutorFactory.create(),
                    ViolationContext(plugin, "Envoy $categoryId rarity $id Open Effects")
                )
            ),
            look = look(config)
        )
    }

    private fun look(config: Config) = RarityLook(
        block = Blocks.lookup(config.getString("block")),
        hologram = RarityHologram(
            message = config.getFormattedString("hologram.message"),
            height = config.getDouble("hologram.height")
        ),
        itemDisplay = RarityItemDisplay(
            isEnabled = config.getBool("item-display.enabled"),
            height = config.getDouble("item-display.height"),
            delay = config.getInt("item-display.delay").coerceAtLeast(1),
            name = config.getFormattedString("item-display.name")
        ),
        fireworks = EnvoyFireworks.fromConfig(config.getSubsectionOrNull("fireworks")),
        spawnSound = config.getSubsectionOrNull("spawn-sound")?.let { PlayableSound.create(it) },
        compass = RarityCompass(
            isShown = if (config.has("show_on_compass")) config.getBool("show_on_compass") else true,
            color = config.getStringOrNull("compass_color")?.let { EnvoyFireworks.parseColorOrNull(it) }
        )
    )
}
