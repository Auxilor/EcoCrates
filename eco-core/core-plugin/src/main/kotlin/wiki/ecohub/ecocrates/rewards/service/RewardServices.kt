package wiki.ecohub.ecocrates.rewards.service

import wiki.ecohub.ecocrates.rewards.ui.ChanceFormat
import wiki.ecohub.core.platform.PermissionMultipliers

/** What every reward shares: permission multipliers, the per-tick weight cache and chance formatting. */
class RewardServices(
    val multipliers: PermissionMultipliers,
    val displayWeights: DisplayRewardWeights,
    val chanceFormat: ChanceFormat
)
