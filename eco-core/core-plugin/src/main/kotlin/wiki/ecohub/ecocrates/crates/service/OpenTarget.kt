package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrate
import org.bukkit.Location

/**
 * Where an open plays.
 *
 * @property location Where the rolls play, or null for the player's eyes.
 * @property placedCrate The placed crate being opened, if any.
 */
data class OpenTarget(
    val location: Location? = null,
    val placedCrate: PlacedCrate? = null
)
