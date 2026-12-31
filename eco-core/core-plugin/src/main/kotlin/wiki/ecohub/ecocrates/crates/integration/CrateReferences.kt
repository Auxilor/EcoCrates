package wiki.ecohub.ecocrates.crates.integration

import wiki.ecohub.ecocrates.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocrates.crates.service.roll.Rolls
import wiki.ecohub.ecocrates.keys.service.SharedKey
import wiki.ecohub.ecocrates.rewards.integration.MultiRewardSettingsReader
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.ui.PreviewMenus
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
