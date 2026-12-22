package wiki.ecohub.ecocrates.crates.ui.roll

import wiki.ecohub.ecocrates.crates.model.roll.ChoiceRolls
import wiki.ecohub.ecocrates.crates.model.roll.GuiRollLayout
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.core.plugin.EcoPlugin

private const val WORLD_ROLL_MAX_REWARDS = 5

/** The roll animations EcoCrates ships. */
fun builtInRolls(plugin: EcoPlugin): List<RollFactory> {
    fun setting(path: String): Int = plugin.configYml.getInt(path)

    return listOf(
        RollFactory("csgo", ::RollCSGO, isGuiRoll = true) { GuiRollLayout.CSGO_MAX_LANES },
        RollFactory("slot_machine", ::RollSlotMachine, isGuiRoll = true) { GuiRollLayout.slotMachineCapacity },
        RollFactory("flash", ::RollFlash) { WORLD_ROLL_MAX_REWARDS },
        RollFactory("cycle", ::RollCycle) { WORLD_ROLL_MAX_REWARDS },
        RollFactory("encircle", ::RollEncircle) {
            RingItems.capacity(setting("rolls.encircle.items"))
        },
        RollFactory("orbit_collapse", ::RollOrbitCollapse) {
            RingItems.capacity(setting("rolls.orbit_collapse.items"))
        },
        RollFactory("sky_drop", ::RollSkyDrop) { WORLD_ROLL_MAX_REWARDS },
        RollFactory("vortex", ::RollVortex) { RingItems.capacity(setting("rolls.vortex.items")) },
        RollFactory("roulette", ::RollRoulette) {
            RingItems.capacity(setting("rolls.roulette.items"))
        },
        RollFactory("strike", ::RollStrike) { WORLD_ROLL_MAX_REWARDS },
        RollFactory("delivery", ::RollDelivery) { Int.MAX_VALUE },
        RollFactory("hologram", ::RollHologram) { WORLD_ROLL_MAX_REWARDS },
        RollFactory("elimination", ::RollElimination, isGuiRoll = true) {
            GuiRollLayout.eliminationCapacity(setting("rolls.elimination.candidates"))
        },
        RollFactory("pick", ::RollPick, isGuiRoll = true) { ChoiceRolls.PICK_MAX_REWARDS },
        RollFactory("choose", ::RollChoose, isGuiRoll = true) { Int.MAX_VALUE },
        RollFactory("match", ::RollMatch, isGuiRoll = true) {
            ChoiceRolls.matchCapacity(ChoiceRolls.matchToMatch(setting("rolls.match.to-match")))
        },
        RollFactory("quick", ::RollQuick) { WORLD_ROLL_MAX_REWARDS },
        RollFactory("instant", ::RollInstant, isGuiRoll = true) { Int.MAX_VALUE },
        RollFactory("semi_instant", ::RollSemiInstant) { Int.MAX_VALUE }
    )
}
