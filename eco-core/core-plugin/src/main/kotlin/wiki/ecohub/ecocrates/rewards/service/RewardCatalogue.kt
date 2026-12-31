package wiki.ecohub.ecocrates.rewards.service

import wiki.ecohub.ecocrates.api.reward.RewardsManager
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.ecocrates.api.reward.Reward as RewardApi

/** The API view of the loaded rewards, their weights and win counts. */
class RewardCatalogue(
    private val all: () -> Collection<Reward>,
    private val find: (String) -> Reward?
) : RewardsManager {
    override fun getRewards(): Collection<RewardApi> = all()

    override fun getReward(id: String): RewardApi? = find(id)

    override fun getWeight(player: Player, reward: RewardApi): Double = find(reward.id)?.getWeight(player) ?: 0.0

    override fun getEffectiveWeight(player: Player, reward: RewardApi): Double =
        find(reward.id)?.getEffectiveWeight(player) ?: 0.0

    override fun getChance(player: Player, reward: RewardApi, among: Collection<RewardApi>): Double =
        find(reward.id)?.getPercentageChance(player, among.mapNotNull { find(it.id) }) ?: 0.0

    override fun getWins(player: OfflinePlayer, reward: RewardApi): Int = find(reward.id)?.getWins(player) ?: 0

    override fun resetWins(player: OfflinePlayer, reward: RewardApi) {
        find(reward.id)?.resetWins(player)
    }

    override fun getTotalWins(reward: RewardApi): Int = find(reward.id)?.getTotalWins() ?: 0

    override fun resetTotalWins(reward: RewardApi) {
        find(reward.id)?.resetTotalWins()
    }
}
