package wiki.ecohub.ecocrates.effectssystem

import wiki.ecohub.ecocrates.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.effectssystem.conditions.ConditionEnvoyStarted
import wiki.ecohub.ecocrates.effectssystem.effects.EffectEndEnvoy
import wiki.ecohub.ecocrates.effectssystem.effects.EffectGivePouch
import wiki.ecohub.ecocrates.effectssystem.effects.EffectGiveVirtualKey
import wiki.ecohub.ecocrates.effectssystem.effects.EffectResetRewardWins
import wiki.ecohub.ecocrates.effectssystem.effects.EffectRewardWeightMultiplier
import wiki.ecohub.ecocrates.effectssystem.effects.EffectStartEnvoy
import wiki.ecohub.ecocrates.effectssystem.filters.FilterCrate
import wiki.ecohub.ecocrates.effectssystem.filters.FilterCrateReward
import wiki.ecohub.ecocrates.effectssystem.filters.FilterEnvoyReward
import wiki.ecohub.ecocrates.effectssystem.filters.FilterEnvoyType
import wiki.ecohub.ecocrates.effectssystem.filters.FilterPouch
import wiki.ecohub.ecocrates.effectssystem.filters.FilterPouchRarity
import wiki.ecohub.ecocrates.effectssystem.triggers.TriggerCrateOpen
import wiki.ecohub.ecocrates.effectssystem.triggers.TriggerCrateWin
import wiki.ecohub.ecocrates.effectssystem.triggers.TriggerOpenEnvoy
import wiki.ecohub.ecocrates.effectssystem.triggers.TriggerPouchOpen
import wiki.ecohub.ecocrates.effectssystem.triggers.TriggerPouchWin
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.ecocrates.pouches.service.Pouch
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every effects system node EcoCrates adds. */
class EffectsSystemRegistrations(
    private val crates: ConfigDrivenRegistry<Crate>,
    private val rewards: ConfigDrivenRegistry<Reward>,
    private val pouches: ConfigDrivenRegistry<Pouch>,
    private val envoys: ConfigDrivenRegistry<EnvoyCategory>,
    private val sessions: EnvoySessions
) {
    fun register() {
        Effects.register(EffectRewardWeightMultiplier(rewards))
        Effects.register(EffectGiveVirtualKey(crates::find))
        Effects.register(EffectResetRewardWins(rewards::find))
        Effects.register(EffectStartEnvoy(sessions, envoys::find))
        Effects.register(EffectEndEnvoy(sessions))
        Effects.register(EffectGivePouch(pouches::find))
        Conditions.register(ConditionEnvoyStarted(sessions))
        Filters.register(FilterCrate)
        Filters.register(FilterCrateReward)
        Filters.register(FilterEnvoyType)
        Filters.register(FilterEnvoyReward)
        Filters.register(FilterPouch)
        Filters.register(FilterPouchRarity)
        Triggers.register(TriggerCrateOpen)
        Triggers.register(TriggerCrateWin(rewards))
        Triggers.register(TriggerOpenEnvoy)
        Triggers.register(TriggerPouchOpen)
        Triggers.register(TriggerPouchWin(rewards))
    }
}
