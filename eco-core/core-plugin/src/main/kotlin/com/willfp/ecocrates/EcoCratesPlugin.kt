package com.willfp.ecocrates

import com.willfp.ecocrates.api.EcoCratesApi
import com.willfp.ecocrates.commands.CommandCatalogue
import com.willfp.ecocrates.commands.CommandServices
import com.willfp.ecocrates.commands.CrateCommandTools
import com.willfp.ecocrates.commands.EnvoyCommandTools
import com.willfp.ecocrates.commands.ecoCratesCommand
import com.willfp.ecocrates.commands.ecoEnvoyCommand
import com.willfp.ecocrates.conversion.integration.ConverterLoaders
import com.willfp.ecocrates.conversion.service.ConversionContext
import com.willfp.ecocrates.conversion.service.Converters
import com.willfp.ecocrates.core.api.EcoCratesServices
import com.willfp.ecocrates.core.error.LoadReport
import com.willfp.ecocrates.core.lifecycle.LifecycleManager
import com.willfp.ecocrates.core.persistence.CrateDataKeys
import com.willfp.ecocrates.core.placeholders.PlaceholderRegistrar
import com.willfp.ecocrates.core.registry.ConfigDrivenRegistry
import com.willfp.ecocrates.crates.integration.CrateLeaderboards
import com.willfp.ecocrates.crates.integration.CrateLoader
import com.willfp.ecocrates.crates.integration.CratePlaceholders
import com.willfp.ecocrates.crates.integration.CrateReaders
import com.willfp.ecocrates.crates.integration.CrateReferences
import com.willfp.ecocrates.crates.integration.OpeningComponents
import com.willfp.ecocrates.crates.integration.PlacedCrateListener
import com.willfp.ecocrates.crates.service.Crate
import com.willfp.ecocrates.crates.service.CrateCatalogue
import com.willfp.ecocrates.crates.service.CrateOpener
import com.willfp.ecocrates.crates.service.CrateRewarding
import com.willfp.ecocrates.crates.service.CrateServices
import com.willfp.ecocrates.crates.service.PlacedCrateOpener
import com.willfp.ecocrates.crates.service.placed.PlacedCrateCatalogue
import com.willfp.ecocrates.crates.service.placed.PlacedCrateEnvironment
import com.willfp.ecocrates.crates.service.placed.PlacedCrates
import com.willfp.ecocrates.crates.service.roll.Rolls
import com.willfp.ecocrates.crates.ui.PayToOpenConfirmMenu
import com.willfp.ecocrates.crates.ui.placed.CrateDisplay
import com.willfp.ecocrates.crates.ui.placed.crateParticleAnimations
import com.willfp.ecocrates.crates.ui.roll.builtInRolls
import com.willfp.ecocrates.envoys.integration.EnvoyComponents
import com.willfp.ecocrates.keys.integration.KeyComponents
import com.willfp.ecocrates.keys.integration.PendingItemsListener
import com.willfp.ecocrates.libreforge.LibreforgeRegistrations
import com.willfp.ecocrates.pouches.integration.PouchComponents
import com.willfp.ecocrates.pouches.integration.PouchReferences
import com.willfp.ecocrates.pouches.service.Pouch
import com.willfp.ecocrates.pouches.service.PouchServices
import com.willfp.ecocrates.rewards.integration.MultiRewardSettingsReader
import com.willfp.ecocrates.rewards.integration.RewardLoader
import com.willfp.ecocrates.rewards.integration.RewardPlaceholders
import com.willfp.ecocrates.rewards.integration.rewardMultipliers
import com.willfp.ecocrates.rewards.service.DisplayRewardWeights
import com.willfp.ecocrates.rewards.service.PendingRewards
import com.willfp.ecocrates.rewards.service.Reward
import com.willfp.ecocrates.rewards.service.RewardCatalogue
import com.willfp.ecocrates.rewards.service.RewardResolver
import com.willfp.ecocrates.rewards.service.RewardServices
import com.willfp.ecocrates.rewards.service.RewardSources
import com.willfp.ecocrates.rewards.ui.ChanceFormat
import com.willfp.ecocrates.rewards.ui.PreviewMenus
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.platform.PermissionMultipliers
import wiki.ecohub.core.plugin.EcoPlugin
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

        LibreforgeRegistrations(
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
