package wiki.ecohub.ecocrates

import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.platform.PermissionMultipliers
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecocrates.api.EcoCratesApi
import wiki.ecohub.ecocrates.commands.CommandCatalogue
import wiki.ecohub.ecocrates.commands.CommandServices
import wiki.ecohub.ecocrates.commands.CrateCommandTools
import wiki.ecohub.ecocrates.commands.EnvoyCommandTools
import wiki.ecohub.ecocrates.commands.ecoCratesCommand
import wiki.ecohub.ecocrates.commands.ecoEnvoyCommand
import wiki.ecohub.ecocrates.conversion.integration.ConverterLoaders
import wiki.ecohub.ecocrates.conversion.service.ConversionContext
import wiki.ecohub.ecocrates.conversion.service.Converters
import wiki.ecohub.ecocrates.core.api.EcoCratesServices
import wiki.ecohub.ecocrates.core.error.LoadReport
import wiki.ecohub.ecocrates.core.lifecycle.LifecycleManager
import wiki.ecohub.ecocrates.core.persistence.CrateDataKeys
import wiki.ecohub.ecocrates.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecocrates.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocrates.crates.integration.CrateLeaderboards
import wiki.ecohub.ecocrates.crates.integration.CrateLoader
import wiki.ecohub.ecocrates.crates.integration.CratePlaceholders
import wiki.ecohub.ecocrates.crates.integration.CrateReaders
import wiki.ecohub.ecocrates.crates.integration.CrateReferences
import wiki.ecohub.ecocrates.crates.integration.OpeningComponents
import wiki.ecohub.ecocrates.crates.integration.PlacedCrateListener
import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.CrateCatalogue
import wiki.ecohub.ecocrates.crates.service.CrateOpener
import wiki.ecohub.ecocrates.crates.service.CrateRewarding
import wiki.ecohub.ecocrates.crates.service.CrateServices
import wiki.ecohub.ecocrates.crates.service.PlacedCrateOpener
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrateCatalogue
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrateEnvironment
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrates
import wiki.ecohub.ecocrates.crates.service.roll.Rolls
import wiki.ecohub.ecocrates.crates.ui.PayToOpenConfirmMenu
import wiki.ecohub.ecocrates.crates.ui.placed.CrateDisplay
import wiki.ecohub.ecocrates.crates.ui.placed.crateParticleAnimations
import wiki.ecohub.ecocrates.crates.ui.roll.builtInRolls
import wiki.ecohub.ecocrates.effectssystem.EffectsSystemRegistrations
import wiki.ecohub.ecocrates.envoys.integration.EnvoyComponents
import wiki.ecohub.ecocrates.keys.integration.KeyComponents
import wiki.ecohub.ecocrates.keys.integration.PendingItemsListener
import wiki.ecohub.ecocrates.pouches.integration.PouchComponents
import wiki.ecohub.ecocrates.pouches.integration.PouchReferences
import wiki.ecohub.ecocrates.pouches.service.Pouch
import wiki.ecohub.ecocrates.pouches.service.PouchServices
import wiki.ecohub.ecocrates.rewards.integration.MultiRewardSettingsReader
import wiki.ecohub.ecocrates.rewards.integration.RewardLoader
import wiki.ecohub.ecocrates.rewards.integration.RewardPlaceholders
import wiki.ecohub.ecocrates.rewards.integration.rewardMultipliers
import wiki.ecohub.ecocrates.rewards.service.DisplayRewardWeights
import wiki.ecohub.ecocrates.rewards.service.PendingRewards
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardCatalogue
import wiki.ecohub.ecocrates.rewards.service.RewardResolver
import wiki.ecohub.ecocrates.rewards.service.RewardServices
import wiki.ecohub.ecocrates.rewards.service.RewardSources
import wiki.ecohub.ecocrates.rewards.ui.ChanceFormat
import wiki.ecohub.ecocrates.rewards.ui.PreviewMenus
import wiki.ecohub.game.block.guard.guardBlocks
import wiki.ecohub.game.block.guard.preventPlacing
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

    private val keys: KeyComponents = KeyComponents(this, report, dataKeys, lookups::crate)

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
    private val opening: OpeningComponents = OpeningComponents(this, pendingRewards)

    private val placedCrates: PlacedCrates = PlacedCrates(
        this,
        lookups::crate,
        PlacedCrateEnvironment(this, opening.rollItems, opening.displayItems)
    )
    private val resolver: RewardResolver = RewardResolver(lookups::reward)
    private val crateRewarding: CrateRewarding = CrateRewarding(pendingRewards, resolver)
    private val crateOpener: CrateOpener = CrateOpener(this, crateRewarding, opening.state)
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
            references = CrateReferences(keys.registry, rewardRegistry, rolls) { particleAnimations },
            readers = readers,
            services = CrateServices(
                opener = crateOpener,
                placedOpener = PlacedCrateOpener(
                    plugin = this,
                    opener = crateOpener,
                    placedCrateAt = placedCrates::getPlacedCrateAt,
                    payConfirm = PayToOpenConfirmMenu(this),
                    openingPlayers = opening.openingPlayers
                ),
                rewarding = crateRewarding,
                findReward = { rewardRegistry.find(it) },
                lang = { langYml.getMessage(it) }
            )
        ),
        report = report
    )

    private val pouches: PouchComponents = PouchComponents(
        plugin = this,
        report = report,
        dataKeys = dataKeys,
        references = PouchReferences(lookups::reward, rolls),
        readers = readers,
        services = PouchServices(opening.state, pendingRewards, resolver) { langYml.getMessage(it) }
    )

    private val envoys: EnvoyComponents = EnvoyComponents(this, report, dataKeys, lookups::reward)

    private val pendingItems: PendingItemsListener = PendingItemsListener(
        listOf(
            keys.grants::grantPending,
            pouches::grantPending,
            envoys.items::grantPending,
            pendingRewards::grantPending
        )
    )
    private val converters: Converters = Converters()
    private val leaderboards: CrateLeaderboards =
        CrateLeaderboards(this, { crateRegistry.all() }, lookups::crate)
    private val lifecycle: LifecycleManager =
        LifecycleManager(this, listOf(CrateDisplay(this, placedCrates), envoys.ticker))

    private val commandServices: CommandServices = CommandServices(
        plugin = this,
        catalogue = CommandCatalogue(crateRegistry, keys.registry, rewardRegistry, pouches.registry, envoys.registry),
        crateTools = CrateCommandTools(placedCrates, keys.menu, converters) { particleAnimations.reload() },
        envoyTools = EnvoyCommandTools(envoys.sessions, envoys.points, envoys.items),
        grantPending = pendingItems::grantPending
    )

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(
        keys.registry,
        rewardRegistry,
        crateRegistry,
        pouches.registry,
        envoys.registry
    )

    override fun handleEnable() {
        guardBlocks(stopsPistons = true, stopsFire = true) { placedCrates.getCrateAt(it.location) != null }
        preventPlacing { keys.isKey(it) || pouches.isPouch(it) }

        EffectsSystemRegistrations(
            crates = crateRegistry,
            rewards = rewardRegistry,
            pouches = pouches.registry,
            envoys = envoys.registry,
            sessions = envoys.sessions
        ).register()

        server.servicesManager.register(
            EcoCratesApi::class.java,
            EcoCratesServices(
                crates = CrateCatalogue({ crateRegistry.all() }, lookups::crate, crateOpener),
                keys = keys.catalogue(),
                rewards = RewardCatalogue({ rewardRegistry.all() }, lookups::reward),
                pouches = pouches.catalogue(),
                envoys = envoys.catalogue(),
                placedCrates = PlacedCrateCatalogue(placedCrates, lookups::crate)
            ),
            this,
            ServicePriority.Normal
        )

        leaderboards.registerTopPlaceholders()

        opening.rollItems.sweepLoadedChunks()

        pendingRewards.register()
    }

    override fun handleDisable() {
        opening.activeRolls.finalizeAll(queueForLater = true)

        placedCrates.removeAll()
        envoys.shutdown()
    }

    /**
     * Rebuild the session against the freshly loaded categories.
     */
    override fun handleReload() {
        leaderboards.reload()

        opening.activeRolls.finalizeAll(queueForLater = false)

        multipliers.reload()
        keys.menu.update()
        placedCrates.reload()

        envoys.reload()

        lifecycle.restart()

        placeholderRegistrar.registerAll(
            listOf(
                CratePlaceholders { crateRegistry.all() },
                RewardPlaceholders { rewardRegistry.all() },
                pouches.placeholders(),
                envoys.placeholders()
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

    override fun loadListeners(): List<Listener> = envoys.listeners(resolver) + opening.listeners() + listOf(
        PlacedCrateListener(this, placedCrates),
        pendingItems,
        pouches.listener()
    )

    override fun loadDisplayModules(): List<DisplayModule> = listOf(
        keys.displayModule()
    )

    override fun getExternalProviderLoaders(): List<ExternalProviderLoader> =
        ConverterLoaders(converters, ConversionContext(this, lookups::crate, placedCrates, rolls)).loaders()

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_crates") { crateRegistry.all().size },
        EcoMetricsChart.SingleLine("total_keys") { keys.registry.all().size },
        EcoMetricsChart.SingleLine("total_rewards") { rewardRegistry.all().size },
        EcoMetricsChart.SingleLine("total_particle_animations") { particleAnimations.values().size },
        EcoMetricsChart.SingleLine("placed_crates") { placedCrates.values().size },
        EcoMetricsChart.SingleLine("total_envoys") { envoys.registry.all().size },
        EcoMetricsChart.SingleLine("active_envoy_crates") { envoys.sessions.remaining() },
        EcoMetricsChart.SingleLine("total_pouches") { pouches.registry.all().size },
        EcoMetricsChart.SimplePie("leaderboard_enabled") {
            if (configYml.getBool("leaderboard.enabled")) "enabled" else "disabled"
        }
    )

    /** Lookups and callbacks handed out before the registries they read are declared. */
    private inner class Lookups {
        fun reward(id: String): Reward? = rewardRegistry.find(id)

        fun crate(id: String): Crate? = crateRegistry.find(id)

        fun pouch(id: String): Pouch? = pouches.registry.find(id)
    }
}
