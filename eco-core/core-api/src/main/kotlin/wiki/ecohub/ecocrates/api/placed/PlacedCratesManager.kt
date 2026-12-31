package wiki.ecohub.ecocrates.api.placed

import wiki.ecohub.ecocrates.api.crate.Crate
import org.bukkit.Location

/** The crates placed in the world. */
interface PlacedCratesManager {
    /** The crate placed at the block [location], or null. */
    fun getCrateAt(location: Location): Crate?

    /** Every placed crate, by block location. */
    fun getPlaced(): Map<Location, Crate>

    /** Places [crate] at the block [location], replacing any crate there, as `/ecocrates set` does. */
    fun place(location: Location, crate: Crate)

    /** Removes the crate at the block [location], as breaking it does. */
    fun remove(location: Location)
}
