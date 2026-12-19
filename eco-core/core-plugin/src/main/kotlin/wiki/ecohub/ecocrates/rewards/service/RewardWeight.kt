package wiki.ecohub.ecocrates.rewards.service

/**
 * One reward's weight for one player.
 *
 * [weight] The weight before permission multipliers.
 * [effectiveWeight] The weight after permission multipliers.
 */
class RewardWeight(
    val reward: Reward,
    val weight: Double,
    val effectiveWeight: Double
)
