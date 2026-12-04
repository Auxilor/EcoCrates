package com.willfp.ecocrates.rewards.service

import com.willfp.ecocrates.core.persistence.CrateDataKeys
import com.willfp.ecocrates.rewards.model.PendingRewardEntry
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
        val entry = PendingRewardEntry(source.sourceType, source.id, reward.id).serialize()
        player.profile.write(keys.pendingRewards, player.profile.read(keys.pendingRewards) + entry)
    }

    fun grantPending(player: Player) {
        val pending = player.profile.read(keys.pendingRewards)

        if (pending.isEmpty()) {
            return
        }

        player.profile.write(keys.pendingRewards, emptyList())

        for (raw in pending) {
            val entry = PendingRewardEntry.parse(raw) ?: continue
            val source = sources.resolve(entry.sourceType, entry.sourceId) ?: continue
            val reward = findReward(entry.rewardId) ?: continue

            source.handleFinish(player, reward)

            player.sendMessage(
                plugin.langYml.getMessage("offline-reward-received")
                    .replace("%reward%", reward.name)
                    .replace("%crate%", source.name)
            )
        }
    }
}
