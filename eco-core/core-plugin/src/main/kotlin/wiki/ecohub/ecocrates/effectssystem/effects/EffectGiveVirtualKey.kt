package wiki.ecohub.ecocrates.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.adjustVirtualKeys
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectGiveVirtualKey(
    private val findCrate: (String) -> Crate?
) : Effect<NoCompileData>("give_virtual_key") {
    override val description = "Gives the player a number of virtual keys for the specified crate."

    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "crate",
            message = "You must specify the crate!",
            description = "The ID of the crate to give virtual keys for.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The number of virtual keys to give.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val crate = player?.let { findCrate(config.getFormattedString("crate", data)) }

        if (player != null && crate != null) {
            crate.adjustVirtualKeys(player, config.getIntFromExpression("amount", data))
        }

        return player != null && crate != null
    }
}
