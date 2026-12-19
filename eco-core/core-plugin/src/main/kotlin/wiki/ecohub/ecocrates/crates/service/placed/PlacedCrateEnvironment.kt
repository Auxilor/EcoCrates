package wiki.ecohub.ecocrates.crates.service.placed

import wiki.ecohub.ecocrates.crates.service.roll.RollItems
import wiki.ecohub.core.plugin.EcoPlugin

/** The plugin services a placed crate's display uses. */
class PlacedCrateEnvironment(
    val plugin: EcoPlugin,
    val rollItems: RollItems,
    val displayItems: CrateDisplayItems
)
