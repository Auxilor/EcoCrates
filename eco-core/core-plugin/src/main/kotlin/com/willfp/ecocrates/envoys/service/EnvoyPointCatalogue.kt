package com.willfp.ecocrates.envoys.service

import com.willfp.ecocrates.api.envoy.EnvoyCategory
import com.willfp.ecocrates.api.envoy.EnvoyPointsManager
import org.bukkit.Location

/** The API view of the saved envoy spawn points. */
class EnvoyPointCatalogue(private val points: EnvoyPoints) : EnvoyPointsManager {
    override fun getPoints(category: EnvoyCategory): Map<Int, Location> = points.get(category.id)

    override fun addPoint(category: EnvoyCategory, location: Location): Int = points.add(category.id, location)

    override fun removePoint(category: EnvoyCategory, number: Int): Boolean = points.remove(category.id, number)
}
