package com.willfp.ecocrates.crates.service.placed

import com.willfp.ecocrates.crates.service.roll.RollItems
import wiki.ecohub.core.plugin.EcoPlugin

/** The plugin services a placed crate's display uses. */
class PlacedCrateEnvironment(
    val plugin: EcoPlugin,
    val rollItems: RollItems,
    val displayItems: CrateDisplayItems
)
