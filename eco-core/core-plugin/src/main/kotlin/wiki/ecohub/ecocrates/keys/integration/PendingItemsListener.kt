package wiki.ecohub.ecocrates.keys.integration

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

/**
 * Hands out offline-queued crate keys, pouches, envoy items and crate rewards when a player joins.
 *
 * @param grants Each slice's grant for one player, run in order.
 */
class PendingItemsListener(private val grants: List<(Player) -> Unit>) : Listener {
    @EventHandler
    fun handleToGet(event: PlayerJoinEvent) {
        grantPending(event.player)
    }

    /** Hands [player] everything queued for them while they were offline. */
    fun grantPending(player: Player) {
        grants.forEach { it(player) }
    }
}
