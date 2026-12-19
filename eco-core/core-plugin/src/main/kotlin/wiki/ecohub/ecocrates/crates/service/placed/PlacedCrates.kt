package wiki.ecohub.ecocrates.crates.service.placed

import wiki.ecohub.ecocrates.core.location.locationFromShortString
import wiki.ecohub.ecocrates.core.location.toShortString
import wiki.ecohub.ecocrates.crates.service.Crate
import org.bukkit.Location
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.StaticBaseConfig
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.ConcurrentHashMap

private class PlacedCratesYml(plugin: EcoPlugin) : StaticBaseConfig(
    "placedcrates",
    plugin,
    ConfigType.YAML
)

class PlacedCrates(
    private val plugin: EcoPlugin,
    private val findCrate: (String) -> Crate?,
    private val environment: PlacedCrateEnvironment
) {
    private val placedCratesYml by lazy { PlacedCratesYml(plugin) }

    private val loaded = ConcurrentHashMap<Location, PlacedCrate>()

    fun getCrateAt(location: Location): Crate? = loaded[location]?.crate

    fun getPlacedCrateAt(location: Location): PlacedCrate? = loaded[location]

    fun setAsCrate(location: Location, crate: Crate) {
        loaded[location] = PlacedCrate(crate, location, environment)
        saveCrate(location, crate)
    }

    private fun saveCrate(location: Location, crate: Crate) {
        placedCratesYml["crates.${location.toShortString()}"] = crate.id
        placedCratesYml.save()
    }

    fun removeCrate(location: Location) {
        loaded[location]?.onRemove()
        loaded.remove(location)

        placedCratesYml["crates.${location.toShortString()}"] = null
        placedCratesYml.save()
    }

    fun reload() {
        for ((location, crate) in loaded) {
            saveCrate(location, crate.crate)
        }

        removeAll()

        for (shortString in placedCratesYml.getSubsection("crates").getKeys(false)) {
            val location = locationFromShortString(shortString)
            val crate = location?.let { findCrate(placedCratesYml.getString("crates.$shortString")) }

            if (location != null && crate != null) {
                loaded[location] = PlacedCrate(crate, location, environment)
            }
        }
    }

    /** Every placed crate, by block location. */
    fun placed(): Map<Location, Crate> = loaded.mapValues { it.value.crate }

    fun removeAll() {
        for (crate in loaded.values) {
            crate.onRemove()
        }

        loaded.clear()
    }

    fun values(): List<PlacedCrate> = loaded.values.toList()
}
