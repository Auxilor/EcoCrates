package com.willfp.ecocrates

import com.willfp.ecocrates.pouch.PouchItem
import com.willfp.ecocrates.crate.key
import wiki.ecohub.game.block.guard.preventPlacing
import com.willfp.ecocrates.commands.ecoCratesCommand
import com.willfp.ecocrates.commands.ecoEnvoyCommand
import com.willfp.ecocrates.converters.Converters
import com.willfp.ecocrates.converters.impl.CrateReloadedConverter
import com.willfp.ecocrates.converters.impl.CrazyCratesConverter
import com.willfp.ecocrates.converters.impl.ExcellentCratesConverter
import com.willfp.ecocrates.converters.impl.SpecializedCratesConverter
import com.willfp.ecocrates.crate.ActiveRolls
import com.willfp.ecocrates.crate.Crates
import com.willfp.ecocrates.crate.KeyGUI
import com.willfp.ecocrates.crate.Keys
import com.willfp.ecocrates.crate.placed.CrateDisplay
import com.willfp.ecocrates.crate.placed.PlacedCrates
import com.willfp.ecocrates.crate.placed.crateParticleAnimations
import com.willfp.ecocrates.crate.rewardMultipliers
import com.willfp.ecocrates.display.KeyDisplay
import com.willfp.ecocrates.envoy.CompassListener
import com.willfp.ecocrates.envoy.EnvoyListener
import com.willfp.ecocrates.envoy.EnvoyPlaceholders
import com.willfp.ecocrates.envoy.Envoys
import com.willfp.ecocrates.envoy.FlareListener
import com.willfp.ecocrates.envoy.compass.EnvoyCompasses
import com.willfp.ecocrates.envoy.session.EnvoySessions
import com.willfp.ecocrates.envoy.session.EnvoyTicker
import com.willfp.ecocrates.libreforge.ConditionEnvoyStarted
import com.willfp.ecocrates.libreforge.EffectEndEnvoy
import com.willfp.ecocrates.libreforge.EffectGivePouch
import com.willfp.ecocrates.libreforge.EffectGiveVirtualKey
import com.willfp.ecocrates.libreforge.EffectResetRewardWins
import com.willfp.ecocrates.libreforge.EffectRewardWeightMultiplier
import com.willfp.ecocrates.libreforge.EffectStartEnvoy
import com.willfp.ecocrates.libreforge.FilterCrate
import com.willfp.ecocrates.libreforge.FilterCrateReward
import com.willfp.ecocrates.libreforge.FilterEnvoyReward
import com.willfp.ecocrates.libreforge.FilterEnvoyType
import com.willfp.ecocrates.libreforge.FilterPouch
import com.willfp.ecocrates.libreforge.FilterPouchRarity
import com.willfp.ecocrates.libreforge.TriggerCrateOpen
import com.willfp.ecocrates.libreforge.TriggerCrateWin
import com.willfp.ecocrates.libreforge.TriggerOpenEnvoy
import com.willfp.ecocrates.libreforge.TriggerPouchOpen
import com.willfp.ecocrates.libreforge.TriggerPouchWin
import com.willfp.ecocrates.pouch.PouchListener
import com.willfp.ecocrates.pouch.Pouches
import com.willfp.ecocrates.reward.PendingRewards
import com.willfp.ecocrates.reward.Rewards
import com.willfp.ecocrates.util.CrateKeyListener
import com.willfp.ecocrates.util.PlacedCrateListener
import com.willfp.ecocrates.util.RollItemListener
import com.willfp.ecocrates.util.RollItems
import org.bukkit.event.Listener
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.guard.guardBlocks
import wiki.ecohub.modules.leaderboards.Leaderboards
import wiki.ecohub.modules.leaderboards.registerCategoryTopPlaceholders
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.text.formatEco

internal lateinit var plugin: EcoCratesPlugin
    private set

/**
 * Plugin entry point. Registers libreforge effects/conditions/filters/triggers,
 * config categories, commands, listeners and display modules on enable, and
 * tears down active envoy state (compasses, sessions) on disable/reload.
 */
class EcoCratesPlugin : EcoPlugin() {
    init {
        plugin = this
    }

    override fun handleEnable() {
        guardBlocks(stopsPistons = true, stopsFire = true) { PlacedCrates.getCrateAt(it.location) != null }
        preventPlacing { it.key != null || PouchItem.readPouchId(it) != null }

        Effects.register(EffectRewardWeightMultiplier)
        Effects.register(EffectGiveVirtualKey)
        Effects.register(EffectResetRewardWins)
        Effects.register(EffectStartEnvoy)
        Effects.register(EffectEndEnvoy)
        Effects.register(EffectGivePouch)
        Conditions.register(ConditionEnvoyStarted)
        Filters.register(FilterCrate)
        Filters.register(FilterCrateReward)
        Filters.register(FilterEnvoyType)
        Filters.register(FilterEnvoyReward)
        Filters.register(FilterPouch)
        Filters.register(FilterPouchRarity)
        Triggers.register(TriggerCrateOpen)
        Triggers.register(TriggerCrateWin)
        Triggers.register(TriggerOpenEnvoy)
        Triggers.register(TriggerPouchOpen)
        Triggers.register(TriggerPouchWin)

        EnvoyPlaceholders.register()

        registerCategoryTopPlaceholders(
            this,
            this.langYml.getString("top.empty-position").formatEco(),
            listOf("opens")
        ) { Crates.getByID(it)?.leaderboard }

        RollItems.sweepLoadedChunks()

        PendingRewards.register()
    }

    override fun handleDisable() {
        ActiveRolls.finalizeAll(queueForLater = true)

        PlacedCrates.removeAll()
        EnvoyCompasses.deactivateAll()
        EnvoySessions.shutdown()
    }

    override fun handleReload() {
        Leaderboards.unregisterAll(this)

        Crates.values().forEach { it.registerLeaderboard() }

        ActiveRolls.finalizeAll(queueForLater = false)

        rewardMultipliers.reload()
        KeyGUI.update()
        PlacedCrates.reload()
        CrateDisplay.start()

        // Rebuild the session against the freshly loaded categories.
        EnvoyCompasses.deactivateAll()
        EnvoySessions.shutdown()
        EnvoySessions.restore()
        EnvoyTicker.start()
    }

    override fun loadConfigCategories(): List<NativeConfigCategory> {
        return listOf(
            Keys,
            Rewards,
            Crates,
            Pouches,
            Envoys
        )
    }

    override fun loadPluginCommands(): List<EcoCommand> {
        return listOf(
            ecoCratesCommand(),
            ecoEnvoyCommand()
        )
    }

    override fun loadListeners(): List<Listener> {
        return listOf(
            PlacedCrateListener,
            CrateKeyListener,
            EnvoyListener,
            FlareListener,
            CompassListener,
            PouchListener,
            RollItemListener
        )
    }

    override fun loadDisplayModules(): List<DisplayModule> {
        return listOf(
            KeyDisplay
        )
    }

    override fun getExternalProviderLoaders(): List<ExternalProviderLoader> {
        return listOf(
            ExternalProviderLoader("CrateReloaded") { Converters.register(CrateReloadedConverter); null },
            ExternalProviderLoader("ExcellentCrates") { Converters.register(ExcellentCratesConverter); null },
            ExternalProviderLoader("CrazyCrates") { Converters.register(CrazyCratesConverter); null },
            ExternalProviderLoader("SpecializedCrates") { Converters.register(SpecializedCratesConverter); null }
        )
    }

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_crates") { Crates.values().size },
        EcoMetricsChart.SingleLine("total_keys") { Keys.values().size },
        EcoMetricsChart.SingleLine("total_rewards") { Rewards.values().size },
        EcoMetricsChart.SingleLine("total_particle_animations") { crateParticleAnimations.values().size },
        EcoMetricsChart.SingleLine("placed_crates") { PlacedCrates.values().size },
        EcoMetricsChart.SingleLine("total_envoys") { Envoys.values().size },
        EcoMetricsChart.SingleLine("active_envoy_crates") { EnvoySessions.remaining() },
        EcoMetricsChart.SingleLine("total_pouches") { Pouches.values().size },
        EcoMetricsChart.SimplePie("leaderboard_enabled") {
            if (configYml.getBool("leaderboard.enabled")) "enabled" else "disabled"
        }
    )
}
