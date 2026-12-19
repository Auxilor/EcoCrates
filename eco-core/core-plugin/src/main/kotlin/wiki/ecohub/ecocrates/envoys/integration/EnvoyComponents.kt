package wiki.ecohub.ecocrates.envoys.integration

import wiki.ecohub.ecocrates.api.envoy.EnvoysManager
import wiki.ecohub.ecocrates.core.error.LoadReport
import wiki.ecohub.ecocrates.core.persistence.CrateDataKeys
import wiki.ecohub.ecocrates.core.placeholders.PlaceholderSource
import wiki.ecohub.ecocrates.core.registry.CategoryOptions
import wiki.ecohub.ecocrates.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocrates.envoys.service.EnvoyCatalogue
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyCooldowns
import wiki.ecohub.ecocrates.envoys.service.EnvoyItemTags
import wiki.ecohub.ecocrates.envoys.service.EnvoyItems
import wiki.ecohub.ecocrates.envoys.service.EnvoyPlacement
import wiki.ecohub.ecocrates.envoys.service.EnvoyPoints
import wiki.ecohub.ecocrates.envoys.service.EnvoyScheduler
import wiki.ecohub.ecocrates.envoys.service.EnvoyTools
import wiki.ecohub.ecocrates.envoys.service.SpawnLocator
import wiki.ecohub.ecocrates.envoys.service.compass.EnvoyCompasses
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessionStore
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySpawner
import wiki.ecohub.ecocrates.envoys.service.session.EnvoyTicker
import wiki.ecohub.ecocrates.envoys.ui.CompassRenderer
import wiki.ecohub.ecocrates.envoys.ui.EnvoyBossBarManager
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardResolver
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
