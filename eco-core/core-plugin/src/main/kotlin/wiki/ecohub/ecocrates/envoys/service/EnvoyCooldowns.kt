package wiki.ecohub.ecocrates.envoys.service

import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil

private const val MILLIS_PER_TICK = 50L

/**
 * Per-player envoy cooldowns, held in memory.
 *
 * These are deliberately not persisted: collection cooldowns are per-rarity
 * and usually shorter than a session, and persisting them would mean
 * registering an unbounded number of PersistentDataKeys at config-load time.
 *
 * `expiries`: key -> expiry timestamp in millis.
 */
class EnvoyCooldowns {
    private val expiries = ConcurrentHashMap<UUID, MutableMap<String, Long>>()

    private fun remaining(player: Player, key: String): Int {
        val expiry = expiries[player.uniqueId]?.get(key)
        val millisLeft = expiry?.let { it - System.currentTimeMillis() } ?: 0

        return if (millisLeft <= 0) 0 else ceil(millisLeft / MILLIS_PER_TICK.toDouble()).toInt()
    }

    private fun apply(player: Player, key: String, ticks: Int) {
        if (ticks > 0) {
            expiries.computeIfAbsent(player.uniqueId) { ConcurrentHashMap() }[key] =
                System.currentTimeMillis() + ticks * MILLIS_PER_TICK
        }
    }

    fun remainingCollection(player: Player, rarity: EnvoyRarity): Int =
        remaining(player, "collect:${rarity.categoryId}:${rarity.id}")

    fun applyCollection(player: Player, rarity: EnvoyRarity) {
        apply(player, "collect:${rarity.categoryId}:${rarity.id}", rarity.collectionCooldown)
    }

    fun remainingFlare(player: Player, categoryId: String): Int =
        remaining(player, "flare:$categoryId")

    fun applyFlare(player: Player, categoryId: String, cooldownTicks: Int) {
        apply(player, "flare:$categoryId", cooldownTicks)
    }
}
