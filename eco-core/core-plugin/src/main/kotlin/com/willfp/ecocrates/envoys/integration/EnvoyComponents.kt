package com.willfp.ecocrates.envoys.integration

import com.willfp.ecocrates.api.envoy.EnvoysManager
import com.willfp.ecocrates.core.error.LoadReport
import com.willfp.ecocrates.core.persistence.CrateDataKeys
import com.willfp.ecocrates.core.placeholders.PlaceholderSource
import com.willfp.ecocrates.core.registry.CategoryOptions
import com.willfp.ecocrates.core.registry.ConfigDrivenRegistry
import com.willfp.ecocrates.envoys.service.EnvoyCatalogue
import com.willfp.ecocrates.envoys.service.EnvoyCategory
import com.willfp.ecocrates.envoys.service.EnvoyCooldowns
import com.willfp.ecocrates.envoys.service.EnvoyItemTags
import com.willfp.ecocrates.envoys.service.EnvoyItems
import com.willfp.ecocrates.envoys.service.EnvoyPlacement
import com.willfp.ecocrates.envoys.service.EnvoyPoints
import com.willfp.ecocrates.envoys.service.EnvoyScheduler
import com.willfp.ecocrates.envoys.service.EnvoyTools
import com.willfp.ecocrates.envoys.service.SpawnLocator
import com.willfp.ecocrates.envoys.service.compass.EnvoyCompasses
import com.willfp.ecocrates.envoys.service.session.EnvoySessionStore
import com.willfp.ecocrates.envoys.service.session.EnvoySessions
import com.willfp.ecocrates.envoys.service.session.EnvoySpawner
import com.willfp.ecocrates.envoys.service.session.EnvoyTicker
import com.willfp.ecocrates.envoys.ui.CompassRenderer
import com.willfp.ecocrates.envoys.ui.EnvoyBossBarManager
import com.willfp.ecocrates.rewards.service.Reward
import com.willfp.ecocrates.rewards.service.RewardResolver
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.recipe.crafting.Recipes

/** The envoy slice's objects, built once by the composition root and handed out from here. */
class EnvoyComponents(
    private val plugin: EcoPlugin,
    report: LoadReport,
    dataKeys: CrateDataKeys,
    findReward: (String) -> Reward?
) {
    private val itemTags = EnvoyItemTags(plugin)

    val registry: ConfigDrivenRegistry<EnvoyCategory> = ConfigDrivenRegistry(
        id = "envoy",
        directory = "envoys",
        displayName = "envoys",
        loader = EnvoyLoader(
            plugin = plugin,
            dataKeys = dataKeys,
            items = EnvoyItemLoader(plugin, itemTags),
            rarities = EnvoyRarityLoader(plugin, findReward)
        ),
        report = report,
        options = CategoryOptions(onBeforeReload = ::unregisterRecipes)
    )

    private val cooldowns = EnvoyCooldowns()

    private val compasses = EnvoyCompasses(plugin)

    val points: EnvoyPoints = EnvoyPoints(plugin)

    val sessions: EnvoySessions = EnvoySessions(
        plugin = plugin,
        store = EnvoySessionStore(plugin, registry::find),
        spawner = EnvoySpawner(plugin, EnvoyPlacement(points, SpawnLocator(plugin))),
        onClose = ::clearDisplays
    )

    private val bossBars = EnvoyBossBarManager(plugin, sessions)

    private val renderer = CompassRenderer(plugin, sessions, compasses, registry::find)

    val items: EnvoyItems = EnvoyItems(plugin) { registry.all() }

    val ticker: EnvoyTicker = EnvoyTicker(
        sessions = sessions,
        compasses = compasses,
        scheduler = EnvoyScheduler(plugin, sessions) { registry.all() },
        displays = listOf(
            { _ -> bossBars.refresh() },
            { tick ->
                // The nearest-N set only changes as players walk or crates are
                // collected, so twice a second is smooth without spamming packets.
                if (tick % 10 == 0) {
                    renderer.refresh()
                }
            }
        )
    )

    fun listeners(resolver: RewardResolver): List<Listener> = listOf(
        EnvoyListener(plugin, sessions, cooldowns, resolver),
        FlareListener(plugin, sessions, cooldowns, itemTags, registry::find),
        CompassListener(plugin, sessions, cooldowns, compasses, itemTags, registry::find)
    )

    fun placeholders(): PlaceholderSource = EnvoyPlaceholders(sessions) { registry.all() }

    fun catalogue(): EnvoysManager =
        EnvoyCatalogue(registry::find, { registry.all() }, sessions, EnvoyTools(points, items))

    /** Saves and despawns the running envoy, as on disable. */
    fun shutdown() {
        compasses.deactivateAll()
        sessions.shutdown()
    }

    /** Rebuilds the running envoy against the freshly loaded envoys. */
    fun reload() {
        shutdown()
        sessions.restore()
    }

    private fun unregisterRecipes() {
        for (category in registry.all()) {
            category.flare?.recipe?.let { Recipes.unregister(it) }
            category.compass?.recipe?.let { Recipes.unregister(it) }
        }
    }

    private fun clearDisplays() {
        compasses.deactivateAll()
        bossBars.clear()
    }
}
