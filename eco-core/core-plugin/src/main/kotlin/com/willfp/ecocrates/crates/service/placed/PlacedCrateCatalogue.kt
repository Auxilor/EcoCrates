package com.willfp.ecocrates.crates.service.placed

import com.willfp.ecocrates.api.placed.PlacedCratesManager
import com.willfp.ecocrates.crates.service.Crate
import org.bukkit.Location
import com.willfp.ecocrates.api.crate.Crate as CrateApi

/** The API view of the placed crates. */
class PlacedCrateCatalogue(
    private val placedCrates: PlacedCrates,
    private val find: (String) -> Crate?
) : PlacedCratesManager {
    override fun getCrateAt(location: Location): CrateApi? = placedCrates.getCrateAt(location.block.location)

    override fun getPlaced(): Map<Location, CrateApi> = placedCrates.placed()

    override fun place(location: Location, crate: CrateApi) {
        val loaded = find(crate.id) ?: return
        val blockLocation = location.block.location
        placedCrates.removeCrate(blockLocation)
        placedCrates.setAsCrate(blockLocation, loaded)
    }

    override fun remove(location: Location) {
        placedCrates.removeCrate(location.block.location)
    }
}
