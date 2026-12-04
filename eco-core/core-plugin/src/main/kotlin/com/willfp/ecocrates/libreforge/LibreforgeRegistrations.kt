package com.willfp.ecocrates.libreforge

import com.willfp.ecocrates.core.registry.ConfigDrivenRegistry
import com.willfp.ecocrates.crates.service.Crate
import com.willfp.ecocrates.envoys.service.EnvoyCategory
import com.willfp.ecocrates.envoys.service.session.EnvoySessions
import com.willfp.ecocrates.libreforge.conditions.ConditionEnvoyStarted
import com.willfp.ecocrates.libreforge.effects.EffectEndEnvoy
import com.willfp.ecocrates.libreforge.effects.EffectGivePouch
import com.willfp.ecocrates.libreforge.effects.EffectGiveVirtualKey
import com.willfp.ecocrates.libreforge.effects.EffectResetRewardWins
import com.willfp.ecocrates.libreforge.effects.EffectRewardWeightMultiplier
import com.willfp.ecocrates.libreforge.effects.EffectStartEnvoy
import com.willfp.ecocrates.libreforge.filters.FilterCrate
import com.willfp.ecocrates.libreforge.filters.FilterCrateReward
import com.willfp.ecocrates.libreforge.filters.FilterEnvoyReward
import com.willfp.ecocrates.libreforge.filters.FilterEnvoyType
import com.willfp.ecocrates.libreforge.filters.FilterPouch
import com.willfp.ecocrates.libreforge.filters.FilterPouchRarity
import com.willfp.ecocrates.libreforge.triggers.TriggerCrateOpen
import com.willfp.ecocrates.libreforge.triggers.TriggerCrateWin
import com.willfp.ecocrates.libreforge.triggers.TriggerOpenEnvoy
import com.willfp.ecocrates.libreforge.triggers.TriggerPouchOpen
import com.willfp.ecocrates.libreforge.triggers.TriggerPouchWin
import com.willfp.ecocrates.pouches.service.Pouch
import com.willfp.ecocrates.rewards.service.Reward
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every libreforge node EcoCrates adds. */
class LibreforgeRegistrations(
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
