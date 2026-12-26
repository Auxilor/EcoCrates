package wiki.ecohub.ecocrates.libreforge.effects

import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/** Libreforge effect `start_envoy`: [description]. */
class EffectStartEnvoy(
    private val sessions: EnvoySessions,
    private val findCategory: (String) -> EnvoyCategory?
) : Effect<NoCompileData>("start_envoy") {
    override val description = "Starts an envoy session for the specified envoy category."

    override val categories = setOf("special")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "category",
            message = "You must specify the envoy category!",
            description = "The ID of the envoy to start.",
            type = ArgType.STRING,
            example = "demo_envoy"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val category = findCategory(config.getFormattedString("category", data)) ?: return false

        return sessions.start(category)
    }
}
