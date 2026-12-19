package wiki.ecohub.ecocrates.envoys.service

import wiki.ecohub.ecocrates.api.envoy.EnvoyLocationType
import wiki.ecohub.ecocrates.api.envoy.EnvoySpawnSettings
import wiki.ecohub.ecocrates.envoys.model.EnvoyFall
import wiki.ecohub.ecocrates.envoys.model.EnvoySchedule
import wiki.ecohub.ecocrates.envoys.model.RadiusBox
import wiki.ecohub.ecocrates.envoys.model.SpawnLocationMode
import wiki.ecohub.ecocrates.envoys.ui.EnvoyBossBar
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.math.weight.weightedRandom
import wiki.ecohub.rules.holder.GlobalDispatcher
import wiki.ecohub.rules.trigger.TriggerData
import java.util.Objects
import kotlin.random.Random
import wiki.ecohub.ecocrates.api.envoy.EnvoyCategory as EnvoyCategoryApi

/**
 * An envoy from the `envoys/` folder: when it runs, where its crates spawn, which rarities they
 * are, and its optional flare, compass, fall and boss bar.
 *
 * [name] is the formatted name.
 */
class EnvoyCategory(
    override val id: String,
    override val name: String,
    private val spawning: EnvoySpawning,
    override val rarities: List<EnvoyRarity>,
    private val extras: EnvoyExtras,
    private val effects: EnvoyEffects
) : KRegistrable, EnvoyCategoryApi {
    override val duration: Int
        get() = spawning.duration

    val schedule: EnvoySchedule
        get() = spawning.schedule

    val locationMode: SpawnLocationMode
        get() = spawning.locationMode

    val radiusBox: RadiusBox?
        get() = spawning.radiusBox

    override val spawns: EnvoySpawnSettings
        get() = EnvoySpawnSettings(
            locationType = EnvoyLocationType.valueOf(locationMode.name),
            minSpawns = spawning.minSpawns,
            maxSpawns = spawning.maxSpawns,
            startTimes = schedule.startTimes,
            intervalTicks = schedule.intervalTicks
        )

    val flare: EnvoyFlare?
        get() = extras.flare

    val compass: EnvoyCompass?
        get() = extras.compass

    val fall: EnvoyFall?
        get() = extras.fall

    val bossbar: EnvoyBossBar?
        get() = extras.bossbar

    override val hasFlare: Boolean
        get() = flare != null

    override val hasCompass: Boolean
        get() = compass != null

    fun rollSpawnCount(random: Random = Random.Default): Int =
        if (spawning.maxSpawns <= spawning.minSpawns) {
            spawning.minSpawns
        } else {
            random.nextInt(from = spawning.minSpawns, until = spawning.maxSpawns + 1)
        }

    fun randomRarity(random: Random = Random.Default): EnvoyRarity? =
        rarities.weightedRandom(random) { it.weight }

    fun getRarity(rarityId: String): EnvoyRarity? =
        rarities.firstOrNull { it.id.equals(rarityId, ignoreCase = true) }

    fun triggerStartEffects(crateCount: Int) {
        effects.start?.trigger(
            TriggerData()
                .dispatch(GlobalDispatcher)
                .apply {
                    addPlaceholders(
                        listOf(
                            NamedValue(identifier = "envoy_category", value = name),
                            NamedValue("envoy_crates", crateCount)
                        )
                    )
                }
        )
    }

    fun triggerEndEffects(
        topCollector: String,
        topCollectorAmount: Int,
        collected: Int,
        remaining: Int
    ) {
        effects.end?.trigger(
            TriggerData()
                .dispatch(GlobalDispatcher)
                .apply {
                    addPlaceholders(
                        listOf(
                            NamedValue(identifier = "envoy_category", value = name),
                            NamedValue(identifier = "envoy_top_collector", value = topCollector),
                            NamedValue("envoy_top_collector_amount", topCollectorAmount),
                            NamedValue("envoy_crates_collected", collected),
                            NamedValue("envoy_crates_remaining", remaining)
                        )
                    )
                }
        )
    }

    override fun equals(other: Any?) = other is EnvoyCategory && other.id == this.id

    override fun hashCode() = Objects.hash(id)

    override fun toString() = "EnvoyCategory{id=$id}"

    override fun getID() = id
}
