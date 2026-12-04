package com.willfp.ecocrates.crates.ui.roll

import com.willfp.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.core.plugin.EcoPlugin

/** The roll animations EcoCrates ships. */
fun builtInRolls(plugin: EcoPlugin): List<RollFactory<*>> = listOf(
    RollCSGO.Factory,
    RollSlotMachine.Factory,
    RollFlash.Factory,
    RollCycle.Factory,
    RollEncircle.Factory(plugin),
    RollOrbitCollapse.Factory(plugin),
    RollSkyDrop.Factory,
    RollVortex.Factory(plugin),
    RollRoulette.Factory(plugin),
    RollStrike.Factory,
    RollDelivery.Factory,
    RollHologram.Factory,
    RollElimination.Factory(plugin),
    RollPick.Factory,
    RollChoose.Factory,
    RollMatch.Factory(plugin),
    RollQuick.Factory,
    RollInstant.Factory,
    RollSemiInstant.Factory
)
