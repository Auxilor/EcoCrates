package com.willfp.ecocrates.envoys.service.session

import com.willfp.ecocrates.envoys.service.EnvoyCategory
import com.willfp.ecocrates.envoys.service.envoyLocationFromString
import com.willfp.ecocrates.envoys.service.toEnvoyString
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.StaticBaseConfig
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID

private class EnvoySessionYml(plugin: EcoPlugin) : StaticBaseConfig(
    "envoysession",
    plugin,
    ConfigType.YAML
)

/**
 * Mirrors the live session to disk so a reload or restart mid-session doesn't
 * leave orphaned blocks in the world with nothing tracking them.
 *
 * Layout:
 *   session:
 *     category: demo_envoy
 *     ticks-remaining: 2400
 *     spawns:
 *       - location: world@100,64,-30
 *         rarity: common
 */
class EnvoySessionStore(
    private val plugin: EcoPlugin,
    private val findCategory: (String) -> EnvoyCategory?
) {
    private val envoySessionYml by lazy { EnvoySessionYml(plugin) }

    @Synchronized
    fun save(session: EnvoySession?) {
        if (session == null) {
            clear()
            return
        }

        envoySessionYml["session.category"] = session.category.id
        envoySessionYml["session.ticks-remaining"] = session.ticksRemaining
        envoySessionYml["session.total-spawned"] = session.totalSpawned
        envoySessionYml["session.spawns"] = session.spawns.map {
            mapOf(
                "location" to it.blockLocation.toEnvoyString(),
                "rarity" to it.rarity.id
            )
        }

        // Collection counts drive the top-collector placeholder and the
        // end-effects, so a reload mid-session must not reset the scoreboard.
        for ((uuid, amount) in session.collectionEntries()) {
            envoySessionYml["session.collections.$uuid"] = amount
        }

        envoySessionYml.save()
    }

    @Synchronized
    fun clear() {
        envoySessionYml["session"] = null
        envoySessionYml.save()
    }

    /**
     * Rebuilds a session from disk without touching the world. The caller is
     * responsible for placing the blocks and starting the visuals.
     *
     * Spawns whose category or rarity no longer exists are dropped with a
     * warning, since there's nothing sensible left to give for them.
     */
    @Synchronized
    fun load(): EnvoySession? {
        val categoryId = envoySessionYml.getStringOrNull("session.category") ?: return null
        val category = findCategory(categoryId)

        if (category == null) {
            plugin.logger.warning(
                "Saved envoy session references unknown envoy '$categoryId' - discarding it."
            )
            clear()
            return null
        }

        val session = EnvoySession(category, envoySessionYml.getInt("session.ticks-remaining"))
        session.totalSpawned = envoySessionYml.getInt("session.total-spawned")

        envoySessionYml.getSubsectionOrNull("session.collections")?.let { collections ->
            for (key in collections.getKeys(false)) {
                val uuid = runCatching { UUID.fromString(key) }.getOrNull() ?: continue
                session.restoreCollection(uuid, collections.getInt(key))
            }
        }

        for (entry in envoySessionYml.getSubsections("session.spawns")) {
            val location = envoyLocationFromString(entry.getString("location"))

            if (location == null) {
                plugin.logger.warning(
                    "Saved envoy session has a spawn in an unloaded or unknown world - skipping it."
                )
                continue
            }

            val rarityId = entry.getString("rarity")
            val rarity = category.getRarity(rarityId)

            if (rarity == null) {
                plugin.logger.warning(
                    "Saved envoy session references unknown rarity '$rarityId' " +
                        "in envoy '$categoryId' - skipping that crate."
                )
                continue
            }

            session.addSpawn(SpawnedEnvoy(category, rarity, location, plugin))
        }

        return session
    }
}
