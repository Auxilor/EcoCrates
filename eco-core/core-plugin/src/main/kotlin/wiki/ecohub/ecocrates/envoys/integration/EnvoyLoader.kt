package wiki.ecohub.ecocrates.envoys.integration

import wiki.ecohub.ecocrates.core.error.LoadContext
import wiki.ecohub.ecocrates.core.persistence.CrateDataKeys
import wiki.ecohub.ecocrates.core.registry.ConfigLoader
import wiki.ecohub.ecocrates.envoys.model.BlockPos
import wiki.ecohub.ecocrates.envoys.model.EnvoyFall
import wiki.ecohub.ecocrates.envoys.model.EnvoySchedule
import wiki.ecohub.ecocrates.envoys.model.RadiusBox
import wiki.ecohub.ecocrates.envoys.model.SpawnLocationMode
import wiki.ecohub.ecocrates.envoys.service.CompassTracking
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyCompass
import wiki.ecohub.ecocrates.envoys.service.EnvoyEffects
import wiki.ecohub.ecocrates.envoys.service.EnvoyExtras
import wiki.ecohub.ecocrates.envoys.service.EnvoyFlare
import wiki.ecohub.ecocrates.envoys.service.EnvoySpawning
import wiki.ecohub.ecocrates.envoys.ui.EnvoyBossBar
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.display.bossbar.getBossBarColor
import wiki.ecohub.ui.display.bossbar.getBossBarOverlay

/** Loads one file from `envoys/`, registering its flare and compass items and recipes when they are enabled. */
class EnvoyLoader(
    private val plugin: EcoPlugin,
    private val dataKeys: CrateDataKeys,
    private val items: EnvoyItemLoader,
    private val rarities: EnvoyRarityLoader
) : ConfigLoader<EnvoyCategory> {
    override fun load(id: String, config: Config, context: LoadContext): EnvoyCategory {
        val name = config.getFormattedString("name")
        val spawning = spawning(config)
        val category = EnvoyCategory(
            id = id,
            name = name,
            spawning = spawning,
            rarities = config.getSubsections("rarities")
                .map { rarities.load(categoryId = id, categoryName = name, config = it) },
            extras = EnvoyExtras(
                flare = config.getSubsectionOrNull("start-flare")
                    ?.takeIf { it.getBool("enabled") }
                    ?.let { flare(id, it) },
                compass = config.getSubsectionOrNull("compass")
                    ?.takeIf { it.getBool("enabled") }
                    ?.let { compass(id, it) },
                fall = config.getSubsectionOrNull("fall")
                    ?.takeIf { it.getBool("enabled") }
                    ?.let { fall ->
                        EnvoyFall(
                            height = (fall.getDoubleOrNull("height") ?: 30.0).coerceAtLeast(1.0),
                            speed = (fall.getDoubleOrNull("speed") ?: 0.25).coerceAtLeast(0.01)
                        )
                    },
                bossbar = config.getSubsectionOrNull("bossbar")
                    ?.takeIf { it.getBool("enabled") }
                    ?.let { bossBar(it) }
            ),
            effects = EnvoyEffects(
                start = Effects.compileChain(
                    config.getSubsections("start-effects"),
                    NormalExecutorFactory.create(),
                    ViolationContext(plugin, "Envoy $id Start Effects")
                ),
                end = Effects.compileChain(
                    config.getSubsections("end-effects"),
                    NormalExecutorFactory.create(),
                    ViolationContext(plugin, "Envoy $id End Effects")
                )
            )
        )

        warnings(category)

        return category
    }

    private fun spawning(config: Config): EnvoySpawning {
        val locationMode = SpawnLocationMode.fromString(config.getString("location-type"))
        val minSpawns = config.getInt("min-spawns").coerceAtLeast(0)

        return EnvoySpawning(
            duration = config.getInt("duration"),
            schedule = EnvoySchedule(config.getStrings("start.time"), config.getInt("start.interval")),
            locationMode = locationMode,
            radiusBox = if (locationMode == SpawnLocationMode.RADIUS) radiusBox(config) else null,
            minSpawns = minSpawns,
            maxSpawns = config.getInt("max-spawns").coerceAtLeast(minSpawns)
        )
    }

    private fun radiusBox(config: Config): RadiusBox? {
        val world = config.getStringOrNull("radius.center.world") ?: return null

        return RadiusBox(
            worldName = world,
            center = BlockPos(
                x = config.getInt("radius.center.x"),
                y = config.getInt("radius.center.y"),
                z = config.getInt("radius.center.z")
            ),
            xRadius = config.getInt("radius.x_radius"),
            yRadius = config.getInt("radius.y_radius"),
            zRadius = config.getInt("radius.z_radius")
        )
    }

    private fun flare(id: String, config: Config) = EnvoyFlare(
        categoryId = id,
        registered = items.flare(id, config, dataKeys.flaresToGet(id)),
        cooldownTicks = config.getInt("cooldown-ticks"),
        resetsSchedule = config.getBool("reset-schedule"),
        price = price(config)
    )

    private fun compass(id: String, config: Config) = EnvoyCompass(
        categoryId = id,
        registered = items.compass(id, config, dataKeys.compassesToGet(id)),
        cooldownTicks = config.getInt("cooldown-ticks"),
        tracking = CompassTracking(
            durationTicks = config.getInt("duration").coerceAtLeast(1),
            maxTracked = config.getInt("max-tracked").coerceAtLeast(1),
            range = config.getInt("range")
        ),
        price = price(config)
    )

    private fun price(config: Config): ConfiguredPrice = config.getSubsectionOrNull("price")
        ?.let { ConfiguredPrice.create(it) }
        ?: ConfiguredPrice.FREE

    private fun bossBar(config: Config) = EnvoyBossBar(
        nameTemplate = if (config.has("name")) config.getFormattedString("name") else null,
        color = config.getBossBarColor("color"),
        style = config.getBossBarOverlay("style")
    )

    private fun warnings(category: EnvoyCategory) {
        if (category.rarities.isEmpty()) {
            plugin.logger.warning("Envoy '${category.id}' has no rarities - it will never spawn anything.")
        }

        if (category.locationMode == SpawnLocationMode.RADIUS && category.radiusBox == null) {
            plugin.logger.warning(
                "Envoy '${category.id}' uses location-type 'radius' but has no valid " +
                    "radius.center.world - it will never spawn anything."
            )
        }
    }
}
