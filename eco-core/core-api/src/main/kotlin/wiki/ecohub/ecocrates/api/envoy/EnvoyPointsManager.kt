package wiki.ecohub.ecocrates.api.envoy

import org.bukkit.Location

/** The saved spawn points of points-mode envoys. */
interface EnvoyPointsManager {
    /** The saved spawn points of [category], by number. */
    fun getPoints(category: EnvoyCategory): Map<Int, Location>

    /** Saves a spawn point, as `/ecocrates envoy set` does. @return Its number. */
    fun addPoint(category: EnvoyCategory, location: Location): Int

    /** Removes a spawn point, as `/ecocrates envoy unset` does. @return False if there was none. */
    fun removePoint(category: EnvoyCategory, number: Int): Boolean
}
