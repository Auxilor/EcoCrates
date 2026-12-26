package wiki.ecohub.ecocrates.conversion.service

import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrates
import wiki.ecohub.ecocrates.crates.service.roll.Rolls
import wiki.ecohub.core.plugin.EcoPlugin

/** What a converter writes into: the plugin's folders, its rolls, and the placed crates. */
class ConversionContext(
    val plugin: EcoPlugin,
    val findCrate: (String) -> Crate?,
    val placedCrates: PlacedCrates,
    val rolls: Rolls
)
