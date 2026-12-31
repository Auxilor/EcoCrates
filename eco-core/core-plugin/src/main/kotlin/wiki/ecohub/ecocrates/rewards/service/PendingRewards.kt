package wiki.ecohub.ecocrates.rewards.service

import wiki.ecohub.ecocrates.core.persistence.CrateDataKeys
import wiki.ecohub.ecocrates.rewards.model.PendingRewardEntry
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.game.entity.player.profile

/** Rewards won while a player was offline or during a shutdown, given on their next join. */
class PendingRewards(
    private val plugin: EcoPlugin,
    private val keys: CrateDataKeys,
    private val sources: RewardSources,
    private val findReward: (String) -> Reward?
) {
    /** Creates the storage key, so the data handler knows about it before the first player joins. */
    fun register(): PersistentDataKey<List<String>> = keys.pendingRewards

    fun queue(player: OfflinePlayer, source: RewardSource, reward: Reward) {
        val entry = PendingRewardEntry(
            sourceType = source.sourceType,
            sourceId = source.id,
            rewardId = reward.id
        ).serialize()
        player.profile.write(keys.pendingRewards, player.profile.read(keys.pendingRewards) + entry)
    }

    fun grantPending(player: Player) {
        val pending = player.profile.read(keys.pendingRewards)

        if (pending.isNotEmpty()) {
            player.profile.write(keys.pendingRewards, emptyList())
        }

        for (entry in pending.mapNotNull { PendingRewardEntry.parse(it) }) {
            val source = sources.resolve(sourceType = entry.sourceType, id = entry.sourceId)
            val reward = source?.let { findReward(entry.rewardId) }

            if (source != null && reward != null) {
                source.handleFinish(player, reward)

                player.sendMessage(
                    plugin.langYml.getMessage("offline-reward-received")
                        .replace(oldValue = "%reward%", newValue = reward.name)
                        .replace(oldValue = "%crate%", newValue = source.name)
                )
            }
        }
    }
}
