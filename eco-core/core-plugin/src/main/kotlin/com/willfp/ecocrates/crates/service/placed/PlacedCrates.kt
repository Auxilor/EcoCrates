package com.willfp.ecocrates.crates.service.placed

import com.willfp.ecocrates.crates.service.Crate
import org.bukkit.Bukkit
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

private fun Location.toShortString(): String {
    return "${world!!.name.lowercase()}@$blockX,$blockY,$blockZ"
}

private fun locationFromShortString(string: String): Location? {
    val split = string.split("@")
    if (split.size != 2) {
        return null
    }
    val coords = split[1].split(",")
    if (coords.size != 3) {
        return null
    }

    val world = Bukkit.getWorlds().firstOrNull { it.name.equals(split[0], true) } ?: return null
    val x = coords[0].toIntOrNull() ?: return null
    val y = coords[1].toIntOrNull() ?: return null
    val z = coords[2].toIntOrNull() ?: return null

    return Location(world, x.toDouble(), y.toDouble(), z.toDouble())
}

class PlacedCrates(
    private val plugin: EcoPlugin,
    private val findCrate: (String) -> Crate?,
    private val environment: PlacedCrateEnvironment
) {
    private val placedCratesYml by lazy { PlacedCratesYml(plugin) }

    private val loaded = ConcurrentHashMap<Location, PlacedCrate>()

    fun getCrateAt(location: Location): Crate? {
        return loaded[location]?.crate
    }

    fun getPlacedCrateAt(location: Location): PlacedCrate? {
        return loaded[location]
    }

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
            val location = locationFromShortString(shortString) ?: continue
            val id = placedCratesYml.getString("crates.$shortString")
            val crate = findCrate(id) ?: continue
            loaded[location] = PlacedCrate(crate, location, environment)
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

    fun values(): List<PlacedCrate> {
        return loaded.values.toList()
    }
}
