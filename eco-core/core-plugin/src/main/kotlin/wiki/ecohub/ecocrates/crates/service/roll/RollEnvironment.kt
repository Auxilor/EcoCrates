package wiki.ecohub.ecocrates.crates.service.roll

import wiki.ecohub.ecocrates.crates.service.open.OpeningPlayers
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The plugin services every roll uses: config and scheduling, marking the item entities a roll
 * spawns, and clearing the opening flag when a GUI roll ends early.
 */
class RollEnvironment(
    val plugin: EcoPlugin,
    val rollItems: RollItems,
    val openingPlayers: OpeningPlayers
)
