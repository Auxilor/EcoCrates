package wiki.ecohub.ecocrates.api.reward

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** The loaded rewards, their weights and their win counts. */
interface RewardsManager {
    /**
     * Get every loaded reward.
     *
     * @return The rewards.
     */
    fun getRewards(): Collection<Reward>

    /**
     * Get a reward by id.
     *
     * @param id The reward id.
     * @return The reward, or null if none has that id.
     */
    fun getReward(id: String): Reward?

    /**
     * [player]'s weight for [reward] before permission multipliers: 0 once won out or without
     * permission. Fires `RewardWeightEvent`.
     */
    fun getWeight(player: Player, reward: Reward): Double

    /** [player]'s weight for [reward] after permission multipliers. */
    fun getEffectiveWeight(player: Player, reward: Reward): Double

    /** The chance, as a percentage, of [player] winning [reward] among [among]. */
    fun getChance(player: Player, reward: Reward, among: Collection<Reward>): Double

    /** How many times [player] has won [reward]; always 0 for a reward with no win cap. */
    fun getWins(player: OfflinePlayer, reward: Reward): Int

    /** Resets [player]'s wins of [reward], as `/ecocrates resetwins` does. */
    fun resetWins(player: OfflinePlayer, reward: Reward)

    /** How many times anyone has won [reward]. */
    fun getTotalWins(reward: Reward): Int

    /** Resets the server-wide win count of [reward], as `/ecocrates resettotalwins` does. */
    fun resetTotalWins(reward: Reward)
}
