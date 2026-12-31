package wiki.ecohub.ecocrates.rewards.service

import org.bukkit.entity.Player
import wiki.ecohub.math.weight.weightedRandom

/** Rewards that can be picked from by weight. */
interface RewardPool {
    val id: String

    /** The ID of a [SourceType]. */
    val sourceType: String

    val rewards: List<Reward>

    fun getRewardWeights(player: Player): List<RewardWeight> =
        rewards.map { it.getRewardWeight(player) }

    fun getRandomReward(player: Player): Reward =
        pickRandomReward(getRewardWeights(player))

    fun getRandomRewards(player: Player, amount: Int): List<Reward> {
        val weights = getRewardWeights(player)
        return List(amount.coerceAtLeast(0)) { pickRandomReward(weights) }
    }

    fun hasRanOutOfRewards(player: Player): Boolean =
        rewards.all { it.getWeight(player) <= 0 }
}

internal fun RewardPool.pickRandomReward(weights: List<RewardWeight>): Reward =
    weights.filter { it.weight > 0 }
        .ifEmpty { weights }
        .weightedRandom { it.effectiveWeight }
        ?.reward
        ?: error("$sourceType '$id' has no rewards")
