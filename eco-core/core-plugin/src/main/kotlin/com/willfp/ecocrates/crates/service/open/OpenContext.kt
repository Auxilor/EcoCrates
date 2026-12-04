package com.willfp.ecocrates.crates.service.open

import com.willfp.ecocrates.crates.service.OpenMethod
import com.willfp.ecocrates.crates.service.placed.PlacedCrate
import org.bukkit.Location

/**
 * Where and how an open happens.
 *
 * @property method How the open was paid for.
 * @property location Where the rolls play.
 * @property placedCrate The placed crate being opened, if any.
 */
data class OpenContext(
    val method: OpenMethod,
    val location: Location,
    val placedCrate: PlacedCrate?
)
