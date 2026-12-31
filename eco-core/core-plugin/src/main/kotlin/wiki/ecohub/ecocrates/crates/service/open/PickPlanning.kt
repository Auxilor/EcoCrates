package wiki.ecohub.ecocrates.crates.service.open

import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import wiki.ecohub.ecocrates.rewards.service.pickReward
import org.bukkit.entity.Player

/**
 * Decide every pick of one open: the guaranteed first reward, then one per bonus won from the bonus chances.
 *
 * @param player The opening player.
 * @param firePick Fires the open event for a pick and returns its reward, or null if it was cancelled.
 * @return The picks, numbered contiguously, or empty if the first pick was cancelled.
 */
internal fun RewardSource.planPicks(
    player: Player,
    firePick: (pickNumber: Int, reward: Reward, isBonus: Boolean) -> Reward?
): List<OpenPick> {
    val bonusCount = if (bonusChances.isEmpty) 0 else bonusChances.count(player, multiRewardSettings.bonusChanceMode)
    val picks = ArrayList<OpenPick>(bonusCount + 1)

    for (index in 0..bonusCount) {
        val isBonus = index > 0
        val reward = pickReward(player = player, taken = picks.map { it.reward }, isBonus = isBonus)
            ?.let { firePick(picks.size + 1, it, isBonus) }

        if (reward != null) {
            picks += OpenPick(number = picks.size + 1, reward = reward, isBonus = isBonus)
        } else if (!isBonus) {
            return emptyList()
        }
    }

    return picks
}
