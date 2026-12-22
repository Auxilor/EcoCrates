package wiki.ecohub.ecocrates.envoys.service.session

import wiki.ecohub.ecocrates.core.location.locationFromShortString
import wiki.ecohub.ecocrates.core.location.toShortString
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.config.Config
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

    /**
     * Collection counts drive the top-collector placeholder and the
     * end-effects, so a reload mid-session must not reset the scoreboard.
     */
    fun save(session: EnvoySession) {
        val spawns = session.spawns.map { spawn ->
            mapOf(
                "location" to spawn.blockLocation.toShortString(),
                "rarity" to spawn.rarity.id
            )
        }
        val collections = session.collectionEntries().mapKeys { "collections.${it.key}" }

        write(
            mapOf(
                "category" to session.category.id,
                "ticks-remaining" to session.ticksRemaining,
                "total-spawned" to session.totalSpawned,
                "spawns" to spawns
            ) + collections
        )
    }

    @Synchronized
    private fun write(values: Map<String, Any>) {
        for ((key, value) in values) {
            envoySessionYml["session.$key"] = value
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
        val categoryId = envoySessionYml.getStringOrNull("session.category")
        val category = categoryId?.let(findCategory)

        if (categoryId != null && category == null) {
            plugin.logger.warning(
                "Saved envoy session references unknown envoy '$categoryId' - discarding it."
            )
            clear()
        }

        return category?.let { restore(it) }
    }

    private fun restore(category: EnvoyCategory): EnvoySession {
        val session = EnvoySession(category, envoySessionYml.getInt("session.ticks-remaining"))
        session.totalSpawned = envoySessionYml.getInt("session.total-spawned")

        val collections = envoySessionYml.getSubsectionOrNull("session.collections")

        for (key in collections?.getKeys(false).orEmpty()) {
            val uuid = runCatching { UUID.fromString(key) }.getOrNull()

            if (uuid != null && collections != null) {
                session.restoreCollection(uuid, collections.getInt(key))
            }
        }

        for (entry in envoySessionYml.getSubsections("session.spawns")) {
            restoreSpawn(category, entry)?.let { session.addSpawn(it) }
        }

        return session
    }

    private fun restoreSpawn(category: EnvoyCategory, entry: Config): SpawnedEnvoy? {
        val location = locationFromShortString(entry.getString("location"))
        val rarityId = entry.getString("rarity")
        val rarity = category.getRarity(rarityId)

        when {
            location == null -> plugin.logger.warning(
                "Saved envoy session has a spawn in an unloaded or unknown world - skipping it."
            )

            rarity == null -> plugin.logger.warning(
                "Saved envoy session references unknown rarity '$rarityId' " +
                    "in envoy '${category.id}' - skipping that crate."
            )

            else -> Unit
        }

        return if (location != null && rarity != null) SpawnedEnvoy(category, rarity, location, plugin) else null
    }
}
