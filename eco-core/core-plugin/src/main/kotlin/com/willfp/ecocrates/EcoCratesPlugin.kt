package com.willfp.ecocrates

import com.willfp.ecocrates.api.EcoCratesApi
import com.willfp.ecocrates.commands.CommandCatalogue
import com.willfp.ecocrates.commands.CommandServices
import com.willfp.ecocrates.commands.CrateCommandTools
import com.willfp.ecocrates.commands.EnvoyCommandTools
import com.willfp.ecocrates.commands.ecoCratesCommand
import com.willfp.ecocrates.commands.ecoEnvoyCommand
import com.willfp.ecocrates.conversion.integration.CrateReloadedConverter
import com.willfp.ecocrates.conversion.integration.CrazyCratesConverter
import com.willfp.ecocrates.conversion.integration.ExcellentCratesConverter
import com.willfp.ecocrates.conversion.integration.SpecializedCratesConverter
import com.willfp.ecocrates.conversion.service.ConversionContext
import com.willfp.ecocrates.conversion.service.Converter
import com.willfp.ecocrates.conversion.service.Converters
import com.willfp.ecocrates.core.api.EcoCratesServices
import com.willfp.ecocrates.core.error.LoadReport
import com.willfp.ecocrates.core.lifecycle.LifecycleManager
import com.willfp.ecocrates.core.persistence.CrateDataKeys
import com.willfp.ecocrates.core.placeholders.PlaceholderRegistrar
import com.willfp.ecocrates.core.registry.CategoryOptions
import com.willfp.ecocrates.core.registry.ConfigDrivenRegistry
import com.willfp.ecocrates.crates.integration.CrateLeaderboards
import com.willfp.ecocrates.crates.integration.CrateLoader
import com.willfp.ecocrates.crates.integration.CratePlaceholders
import com.willfp.ecocrates.crates.integration.CrateReaders
import com.willfp.ecocrates.crates.integration.CrateReferences
import com.willfp.ecocrates.crates.integration.OpeningQuitListener
import com.willfp.ecocrates.crates.integration.PlacedCrateListener
import com.willfp.ecocrates.crates.integration.RollItemListener
import com.willfp.ecocrates.crates.service.Crate
import com.willfp.ecocrates.crates.service.CrateCatalogue
import com.willfp.ecocrates.crates.service.CrateOpenState
import com.willfp.ecocrates.crates.service.CrateOpener
import com.willfp.ecocrates.crates.service.CrateRewarding
import com.willfp.ecocrates.crates.service.CrateServices
import com.willfp.ecocrates.crates.service.PlacedCrateOpener
import com.willfp.ecocrates.crates.service.open.ActiveRolls
import com.willfp.ecocrates.crates.service.open.OpenServices
import com.willfp.ecocrates.crates.service.open.OpenSessions
import com.willfp.ecocrates.crates.service.open.OpeningPlayers
import com.willfp.ecocrates.crates.service.placed.CrateDisplayItems
import com.willfp.ecocrates.crates.service.placed.PlacedCrateEnvironment
import com.willfp.ecocrates.crates.service.placed.PlacedCrates
import com.willfp.ecocrates.crates.service.roll.RollEnvironment
import com.willfp.ecocrates.crates.service.roll.RollItems
import com.willfp.ecocrates.crates.service.roll.RollSession
import com.willfp.ecocrates.crates.service.roll.Rolls
import com.willfp.ecocrates.crates.ui.PayToOpenConfirmMenu
import com.willfp.ecocrates.crates.ui.placed.CrateDisplay
import com.willfp.ecocrates.crates.ui.placed.crateParticleAnimations
import com.willfp.ecocrates.crates.ui.reroll.MultiReRollMenu
import com.willfp.ecocrates.crates.ui.reroll.ReRollMenu
import com.willfp.ecocrates.crates.ui.reroll.RerollMenus
import com.willfp.ecocrates.crates.ui.roll.builtInRolls
import com.willfp.ecocrates.envoys.integration.CompassListener
import com.willfp.ecocrates.envoys.integration.EnvoyItemLoader
import com.willfp.ecocrates.envoys.integration.EnvoyListener
import com.willfp.ecocrates.envoys.integration.EnvoyLoader
import com.willfp.ecocrates.envoys.integration.EnvoyPlaceholders
import com.willfp.ecocrates.envoys.integration.EnvoyRarityLoader
import com.willfp.ecocrates.envoys.integration.FlareListener
import com.willfp.ecocrates.envoys.service.EnvoyCategory
import com.willfp.ecocrates.envoys.service.EnvoyCooldowns
import com.willfp.ecocrates.envoys.service.EnvoyItemTags
import com.willfp.ecocrates.envoys.service.EnvoyItems
import com.willfp.ecocrates.envoys.service.EnvoyPlacement
import com.willfp.ecocrates.envoys.service.EnvoyPoints
import com.willfp.ecocrates.envoys.service.EnvoyScheduler
import com.willfp.ecocrates.envoys.service.SpawnLocator
import com.willfp.ecocrates.envoys.service.compass.EnvoyCompasses
import com.willfp.ecocrates.envoys.service.session.EnvoySessionStore
import com.willfp.ecocrates.envoys.service.session.EnvoySessions
import com.willfp.ecocrates.envoys.service.session.EnvoyTicker
import com.willfp.ecocrates.envoys.ui.CompassRenderer
import com.willfp.ecocrates.envoys.ui.EnvoyBossBarManager
import com.willfp.ecocrates.keys.integration.KeyLoader
import com.willfp.ecocrates.keys.integration.PendingItemsListener
import com.willfp.ecocrates.keys.service.KeyGrants
import com.willfp.ecocrates.keys.service.KeyItemTag
import com.willfp.ecocrates.keys.service.KeyOwnerTag
import com.willfp.ecocrates.keys.service.SharedKey
import com.willfp.ecocrates.keys.ui.KeyDisplay
import com.willfp.ecocrates.keys.ui.KeyMenu
import com.willfp.ecocrates.libreforge.LibreforgeRegistrations
import com.willfp.ecocrates.pouches.integration.PouchListener
import com.willfp.ecocrates.pouches.integration.PouchLoader
import com.willfp.ecocrates.pouches.integration.PouchPlaceholders
import com.willfp.ecocrates.pouches.integration.PouchReferences
import com.willfp.ecocrates.pouches.service.Pouch
import com.willfp.ecocrates.pouches.service.PouchItemTag
import com.willfp.ecocrates.pouches.service.PouchServices
import com.willfp.ecocrates.rewards.integration.MultiRewardSettingsReader
import com.willfp.ecocrates.rewards.integration.RewardLoader
import com.willfp.ecocrates.rewards.integration.RewardPlaceholders
import com.willfp.ecocrates.rewards.integration.rewardMultipliers
import com.willfp.ecocrates.rewards.service.DisplayRewardWeights
import com.willfp.ecocrates.rewards.service.PendingRewards
import com.willfp.ecocrates.rewards.service.Reward
import com.willfp.ecocrates.rewards.service.RewardServices
import com.willfp.ecocrates.rewards.service.RewardSources
import com.willfp.ecocrates.rewards.ui.ChanceFormat
import com.willfp.ecocrates.rewards.ui.PreviewMenus
import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.platform.PermissionMultipliers
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.guard.guardBlocks
import wiki.ecohub.game.block.guard.preventPlacing
import wiki.ecohub.modules.recipe.Recipes
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.ui.display.DisplayModule

/** Composition root: wiring only. */
class EcoCratesPlugin : EcoPlugin() {
    private val lookups = Lookups()
    private val report: LoadReport = LoadReport().apply { quiet = true }
    private val dataKeys: CrateDataKeys = CrateDataKeys(this)
    private val placeholderRegistrar: PlaceholderRegistrar = PlaceholderRegistrar(this)
    private val particleAnimations by lazy { crateParticleAnimations(this) }
    private val multipliers: PermissionMultipliers = rewardMultipliers(this)
    private val chanceFormat: ChanceFormat = ChanceFormat(this)
    private val rolls: Rolls = Rolls().apply { builtInRolls(this@EcoCratesPlugin).forEach { register(it) } }

    private val keyItemTag: KeyItemTag = KeyItemTag(this, lookups::key)
    private val keyRegistry: ConfigDrivenRegistry<SharedKey> = ConfigDrivenRegistry(
        id = "key",
        directory = "keys",
        displayName = "keys",
        loader = KeyLoader(this, dataKeys, keyItemTag, KeyOwnerTag(this)),
        report = report,
        options = CategoryOptions(onBeforeReload = lookups::unregisterKeyRecipes)
    )

    private val rewardRegistry: ConfigDrivenRegistry<Reward> = ConfigDrivenRegistry(
        id = "reward",
        directory = "rewards",
        displayName = "rewards",
        loader = RewardLoader(this, dataKeys, RewardServices(multipliers, DisplayRewardWeights(this), chanceFormat)),
        report = report
    )

    private val pendingRewards: PendingRewards = PendingRewards(
        plugin = this,
        keys = dataKeys,
        sources = RewardSources(findCrate = lookups::crate, findPouch = lookups::pouch),
        findReward = { rewardRegistry.find(it) }
    )
    private val openingPlayers: OpeningPlayers = OpeningPlayers()
    private val openSessions: OpenSessions = OpenSessions(this)
    private val activeRolls: ActiveRolls = ActiveRolls(this, openSessions)
    private val rollItems: RollItems = RollItems(this)
    private val displayItems: CrateDisplayItems = CrateDisplayItems(this)
    private val openState: CrateOpenState = CrateOpenState(
        openingPlayers = openingPlayers,
        sessions = openSessions,
        openServices = OpenServices(
            plugin = this,
            sessions = openSessions,
            rollSession = RollSession(this, activeRolls, openSessions, openingPlayers, pendingRewards),
            rerollOffers = RerollMenus(ReRollMenu(this), MultiReRollMenu(this)),
            pendingRewards = pendingRewards
        ),
        rollEnvironment = RollEnvironment(this, rollItems, openingPlayers)
    )

    private val placedCrates: PlacedCrates = PlacedCrates(
        this,
        lookups::crate,
        PlacedCrateEnvironment(this, rollItems, displayItems)
    )
    private val crateRewarding: CrateRewarding = CrateRewarding(pendingRewards)
    private val crateOpener: CrateOpener = CrateOpener(this, crateRewarding, openState)
    private val readers: CrateReaders = CrateReaders(
        MultiRewardSettingsReader(this),
        PreviewMenus(this, { rewardRegistry.find(it) }, chanceFormat)
    )
    private val crateRegistry: ConfigDrivenRegistry<Crate> = ConfigDrivenRegistry(
        id = "crate",
        directory = "crates",
        displayName = "crates",
        loader = CrateLoader(
            plugin = this,
            dataKeys = dataKeys,
            references = CrateReferences(keyRegistry, rewardRegistry, rolls) { particleAnimations },
            readers = readers,
            services = CrateServices(
                opener = crateOpener,
                placedOpener = PlacedCrateOpener(
                    plugin = this,
                    opener = crateOpener,
                    placedCrateAt = placedCrates::getPlacedCrateAt,
                    payConfirm = PayToOpenConfirmMenu(this),
                    openingPlayers = openingPlayers
                ),
                rewarding = crateRewarding,
                findReward = { rewardRegistry.find(it) },
                lang = { langYml.getMessage(it) }
            )
        ),
        report = report
    )

    private val pouchItemTag: PouchItemTag = PouchItemTag(this)
    private val pouchRegistry: ConfigDrivenRegistry<Pouch> = ConfigDrivenRegistry(
        id = "pouch",
        directory = "pouches",
        displayName = "pouches",
        loader = PouchLoader(
            plugin = this,
            dataKeys = dataKeys,
            references = PouchReferences({ rewardRegistry.find(it) }, rolls, pouchItemTag),
            readers = readers,
            services = PouchServices(openState, pendingRewards) { langYml.getMessage(it) }
        ),
        report = report,
        options = CategoryOptions(onBeforeReload = lookups::unregisterPouchRecipes)
    )

    private val envoyItemTags: EnvoyItemTags = EnvoyItemTags(this)
    private val envoyRegistry: ConfigDrivenRegistry<EnvoyCategory> = ConfigDrivenRegistry(
        id = "envoy",
        directory = "envoys",
        displayName = "envoys",
        loader = EnvoyLoader(
            plugin = this,
            dataKeys = dataKeys,
            items = EnvoyItemLoader(this, envoyItemTags),
            rarities = EnvoyRarityLoader(this) { rewardRegistry.find(it) }
        ),
        report = report,
        options = CategoryOptions(onBeforeReload = lookups::unregisterEnvoyRecipes)
    )
    private val envoyCooldowns: EnvoyCooldowns = EnvoyCooldowns()
    private val envoyCompasses: EnvoyCompasses = EnvoyCompasses(this)
    private val envoyPoints: EnvoyPoints = EnvoyPoints(this)
    private val envoySessions: EnvoySessions = EnvoySessions(
        plugin = this,
        store = EnvoySessionStore(this) { envoyRegistry.find(it) },
        placement = EnvoyPlacement(envoyPoints, SpawnLocator(this)),
        onClose = lookups::clearEnvoyDisplays
    )
    private val envoyBossBars: EnvoyBossBarManager = EnvoyBossBarManager(this, envoySessions)
    private val compassRenderer: CompassRenderer =
        CompassRenderer(this, envoySessions, envoyCompasses, lookups::envoy)
    private val envoyItems: EnvoyItems = EnvoyItems(this) { envoyRegistry.all() }
    private val envoyTicker: EnvoyTicker = EnvoyTicker(
        sessions = envoySessions,
        compasses = envoyCompasses,
        scheduler = EnvoyScheduler(this, envoySessions) { envoyRegistry.all() },
        displays = listOf(
            { _ -> envoyBossBars.refresh() },
            { tick ->
                // The nearest-N set only changes as players walk or crates are
                // collected, so twice a second is smooth without spamming packets.
                if (tick % 10 == 0) {
                    compassRenderer.refresh()
                }
            }
        )
    )

    private val keyMenu: KeyMenu = KeyMenu(this, { keyRegistry.all() }) { crateRegistry.find(it) }
    private val keyGrants: KeyGrants = KeyGrants(this) { keyRegistry.all() }
    private val pendingItems: PendingItemsListener = PendingItemsListener(
        listOf(
            keyGrants::grantPending,
            lookups::grantPendingPouches,
            envoyItems::grantPending,
            pendingRewards::grantPending
        )
    )
    private val converters: Converters = Converters()
    private val conversion: ConversionContext = ConversionContext(this, { crateRegistry.find(it) }, placedCrates, rolls)
    private val leaderboards: CrateLeaderboards =
        CrateLeaderboards(this, { crateRegistry.all() }, lookups::crate)
    private val lifecycle: LifecycleManager =
        LifecycleManager(this, listOf(CrateDisplay(this, placedCrates), envoyTicker))

    private val commandServices: CommandServices = CommandServices(
        plugin = this,
        catalogue = CommandCatalogue(crateRegistry, keyRegistry, rewardRegistry, pouchRegistry, envoyRegistry),
        crateTools = CrateCommandTools(placedCrates, keyMenu, converters) { particleAnimations.reload() },
        envoyTools = EnvoyCommandTools(envoySessions, envoyPoints, envoyItems),
        grantPending = pendingItems::grantPending
    )

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(
        keyRegistry,
        rewardRegistry,
        crateRegistry,
        pouchRegistry,
        envoyRegistry
    )

    override fun handleEnable() {
        guardBlocks(stopsPistons = true, stopsFire = true) { placedCrates.getCrateAt(it.location) != null }
        preventPlacing { keyItemTag.read(it) != null || pouchItemTag.read(it) != null }

        LibreforgeRegistrations(crateRegistry, rewardRegistry, pouchRegistry, envoyRegistry, envoySessions).register()

        server.servicesManager.register(
            EcoCratesApi::class.java,
            EcoCratesServices(CrateCatalogue({ crateRegistry.all() }) { crateRegistry.find(it) }),
            this,
            ServicePriority.Normal
        )

        leaderboards.registerTopPlaceholders()

        rollItems.sweepLoadedChunks()

        pendingRewards.register()
    }

    override fun handleDisable() {
        activeRolls.finalizeAll(queueForLater = true)

        placedCrates.removeAll()
        envoyCompasses.deactivateAll()
        envoySessions.shutdown()
    }

    override fun handleReload() {
        leaderboards.reload()

        activeRolls.finalizeAll(queueForLater = false)

        multipliers.reload()
        keyMenu.update()
        placedCrates.reload()

        // Rebuild the session against the freshly loaded categories.
        envoyCompasses.deactivateAll()
        envoySessions.shutdown()
        envoySessions.restore()

        lifecycle.restart()

        placeholderRegistrar.registerAll(
            listOf(
                CratePlaceholders { crateRegistry.all() },
                RewardPlaceholders { rewardRegistry.all() },
                PouchPlaceholders { pouchRegistry.all() },
                EnvoyPlaceholders(envoySessions) { envoyRegistry.all() }
            )
        )

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        ecoCratesCommand(commandServices),
        ecoEnvoyCommand(commandServices)
    )

    override fun loadListeners(): List<Listener> = listOf(
        PlacedCrateListener(this, placedCrates),
        pendingItems,
        OpeningQuitListener(openingPlayers),
        EnvoyListener(this, envoySessions, envoyCooldowns),
        FlareListener(this, envoySessions, envoyCooldowns, envoyItemTags, lookups::envoy),
        CompassListener(this, envoySessions, envoyCooldowns, envoyCompasses, envoyItemTags, lookups::envoy),
        PouchListener(this, pouchItemTag) { pouchRegistry.find(it) },
        RollItemListener(rollItems, displayItems)
    )

    override fun loadDisplayModules(): List<DisplayModule> = listOf(
        KeyDisplay(this, keyItemTag)
    )

    override fun getExternalProviderLoaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("CrateReloaded") { lookups.registerConverter(CrateReloadedConverter(conversion)) },
        ExternalProviderLoader("ExcellentCrates") { lookups.registerConverter(ExcellentCratesConverter(conversion)) },
        ExternalProviderLoader("CrazyCrates") { lookups.registerConverter(CrazyCratesConverter(conversion)) },
        ExternalProviderLoader("SpecializedCrates") {
            lookups.registerConverter(SpecializedCratesConverter(conversion))
        }
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_crates") { crateRegistry.all().size },
        EcoMetricsChart.SingleLine("total_keys") { keyRegistry.all().size },
        EcoMetricsChart.SingleLine("total_rewards") { rewardRegistry.all().size },
        EcoMetricsChart.SingleLine("total_particle_animations") { particleAnimations.values().size },
        EcoMetricsChart.SingleLine("placed_crates") { placedCrates.values().size },
        EcoMetricsChart.SingleLine("total_envoys") { envoyRegistry.all().size },
        EcoMetricsChart.SingleLine("active_envoy_crates") { envoySessions.remaining() },
        EcoMetricsChart.SingleLine("total_pouches") { pouchRegistry.all().size },
        EcoMetricsChart.SimplePie("leaderboard_enabled") {
            if (configYml.getBool("leaderboard.enabled")) "enabled" else "disabled"
        }
    )

    /** Lookups and callbacks handed out before the registries they read are declared. */
    private inner class Lookups {
        fun registerConverter(converter: Converter): Nothing? {
            converters.register(converter)
            return null
        }

        fun key(id: String): SharedKey? = keyRegistry.find(id)

        fun crate(id: String): Crate? = crateRegistry.find(id)

        fun pouch(id: String): Pouch? = pouchRegistry.find(id)

        fun envoy(id: String): EnvoyCategory? = envoyRegistry.find(id)

        fun unregisterKeyRecipes() {
            keyRegistry.all().forEach { key -> key.recipe?.let { Recipes.unregister(it) } }
        }

        fun unregisterPouchRecipes() {
            pouchRegistry.all().forEach { pouch -> pouch.item.recipe?.let { Recipes.unregister(it) } }
        }

        fun unregisterEnvoyRecipes() {
            for (category in envoyRegistry.all()) {
                category.flare?.recipe?.let { Recipes.unregister(it) }
                category.compass?.recipe?.let { Recipes.unregister(it) }
            }
        }

        fun clearEnvoyDisplays() {
            envoyCompasses.deactivateAll()
            envoyBossBars.clear()
        }

        fun grantPendingPouches(player: Player) {
            pouchRegistry.all().forEach { it.item.grantPending(player) }
        }
    }
}
