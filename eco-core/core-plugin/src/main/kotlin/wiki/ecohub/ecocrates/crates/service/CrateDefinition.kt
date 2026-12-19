package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.crates.model.HologramFrame
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.keys.service.SharedKey
import wiki.ecohub.ecocrates.rewards.model.MultiRewardSettings
import wiki.ecohub.ecocrates.rewards.service.BonusChances
import wiki.ecohub.ecocrates.rewards.service.Reward
import org.bukkit.permissions.Permission
import wiki.ecohub.modules.particles.animation.ParticleData
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.condition.ConditionList

/** Everything a crate config sets, parsed once by the loader. */
class CrateDefinition(
    val sharedKey: SharedKey,
    val rewards: CrateRewards,
    val placement: CratePlacement,
    val access: CrateAccess,
    val effects: CrateEffects,
    val stats: CrateStats
)

/** What a crate gives and how its rewards are shown. */
class CrateRewards(
    val rewards: List<Reward>,
    val bonusChances: BonusChances,
    val multiRewardSettings: MultiRewardSettings,
    val rollFactory: RollFactory<*>
)

/**
 * How a placed crate looks and behaves.
 *
 * [hidesPlacedCrate] If the placed crate's hologram and item are hidden from a player while
 * their roll plays, set per roll type in config.yml.
 */
class CratePlacement(
    val hologram: HologramSettings,
    val randomReward: RandomRewardSettings,
    val particles: List<ParticleData>,
    val isShiftRightClickOpenAllEnabled: Boolean,
    val isOpenAllEffectsPerKey: Boolean,
    val hidesPlacedCrate: Boolean
)

/** The hologram above a placed crate, cycling through [frames] every [ticks]. */
class HologramSettings(
    val frames: List<HologramFrame>,
    val ticks: Int,
    val height: Double
)

/** The floating item above a placed crate that shows a random reward every [delay] ticks. */
class RandomRewardSettings(
    val isEnabled: Boolean,
    val height: Double,
    val delay: Int,
    val name: String
)

/** Who can open a crate and how they pay. */
class CrateAccess(
    val permission: Permission,
    val rerollPermission: Permission,
    val rerollProfile: RerollProfile,
    val payToOpen: PayToOpen
)

/** The effect chains and conditions a crate runs when it opens. */
class CrateEffects(
    val open: Chain?,
    val finish: Chain?,
    val allFinish: Chain?,
    val openConditions: ConditionList
)
