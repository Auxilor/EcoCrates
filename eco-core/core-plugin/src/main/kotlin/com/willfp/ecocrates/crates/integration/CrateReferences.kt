package com.willfp.ecocrates.crates.integration

import com.willfp.ecocrates.core.registry.ConfigDrivenRegistry
import com.willfp.ecocrates.crates.service.roll.Rolls
import com.willfp.ecocrates.keys.service.SharedKey
import com.willfp.ecocrates.rewards.integration.MultiRewardSettingsReader
import com.willfp.ecocrates.rewards.service.Reward
import com.willfp.ecocrates.rewards.ui.PreviewMenus
import wiki.ecohub.modules.particles.animation.ParticleAnimations

/** What a crate config can refer to: keys, rewards, rolls and particle animations. */
class CrateReferences(
    val keys: ConfigDrivenRegistry<SharedKey>,
    val rewards: ConfigDrivenRegistry<Reward>,
    val rolls: Rolls,
    val particleAnimations: () -> ParticleAnimations
)

/** The readers a crate config shares with pouches. */
class CrateReaders(
    val multiRewards: MultiRewardSettingsReader,
    val previews: PreviewMenus
)
