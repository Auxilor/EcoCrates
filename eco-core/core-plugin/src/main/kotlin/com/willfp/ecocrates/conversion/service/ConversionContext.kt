package com.willfp.ecocrates.conversion.service

import com.willfp.ecocrates.crates.service.Crate
import com.willfp.ecocrates.crates.service.placed.PlacedCrates
import com.willfp.ecocrates.crates.service.roll.Rolls
import wiki.ecohub.core.plugin.EcoPlugin

/** What a converter writes into: the plugin's folders, its rolls, and the placed crates. */
class ConversionContext(
    val plugin: EcoPlugin,
    val findCrate: (String) -> Crate?,
    val placedCrates: PlacedCrates,
    val rolls: Rolls
)
