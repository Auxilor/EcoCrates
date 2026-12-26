package wiki.ecohub.ecocrates.rewards.service

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Caches a source's reward weights for one player until the next tick, so a menu that shows
 * every reward works the weights out once rather than once per reward.
 */
class DisplayRewardWeights(private val plugin: EcoPlugin) {
    private data class Key(val player: UUID, val sourceType: String, val sourceId: String)

    private val cache = ConcurrentHashMap<Key, List<RewardWeight>>()

    fun get(player: Player, source: RewardSource): List<RewardWeight> {
        val key = Key(player = player.uniqueId, sourceType = source.sourceType, sourceId = source.id)
        cache[key]?.let { return it }

        return source.getRewardWeights(player).also { weights ->
            cache[key] = weights
            plugin.scheduler.global().run { cache.remove(key) }
        }
    }
}
