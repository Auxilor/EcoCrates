package wiki.ecohub.ecocrates.libreforge.effects

import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/** Libreforge effect `end_envoy`: [description]. */
class EffectEndEnvoy(
    private val sessions: EnvoySessions
) : Effect<NoCompileData>("end_envoy") {
    override val description = "Ends the currently active envoy session, if there is one."

    override val categories = setOf("special")

    override val isPermanent = false

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        if (!sessions.isActive()) {
            return false
        }

        sessions.end()

        return true
    }
}
