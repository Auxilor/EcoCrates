package wiki.ecohub.ecocrates.envoys.service

import wiki.ecohub.ecocrates.core.item.InventoryTake
import wiki.ecohub.ecocrates.api.envoy.EnvoyItemType
import wiki.ecohub.ecocrates.core.persistence.addPending
import wiki.ecohub.ecocrates.core.persistence.takePending
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.player.profile

/** The envoy item named by a command token, ignoring case, or null for an unknown token. */
fun envoyItemType(token: String?): EnvoyItemType? =
    token?.let { raw -> EnvoyItemType.entries.firstOrNull { it.token.equals(raw, ignoreCase = true) } }

/**
 * Shared plumbing for handing out and taking back envoy items, so all four
 * commands behave identically.
 */
class EnvoyItems(
    private val plugin: EcoPlugin,
    private val categories: () -> Collection<EnvoyCategory>
) {
    fun itemFor(category: EnvoyCategory, type: EnvoyItemType): ItemStack? =
        when (type) {
            EnvoyItemType.FLARE -> category.flare?.item
            EnvoyItemType.COMPASS -> category.compass?.item
        }

    private fun matches(category: EnvoyCategory, type: EnvoyItemType, item: ItemStack): Boolean =
        when (type) {
            EnvoyItemType.FLARE -> category.flare?.matches(item) == true
            EnvoyItemType.COMPASS -> category.compass?.matches(item) == true
        }

    private fun toGetKey(category: EnvoyCategory, type: EnvoyItemType): PersistentDataKey<Int>? =
        when (type) {
            EnvoyItemType.FLARE -> category.flare?.toGetKey
            EnvoyItemType.COMPASS -> category.compass?.toGetKey
        }

    /** Returns false if the category has that item disabled. */
    fun give(player: Player, category: EnvoyCategory, type: EnvoyItemType, amount: Int): Boolean {
        val item = itemFor(category, type) ?: return false

        DropQueue(player)
            .addItems(List(amount.coerceAtLeast(1)) { item.clone() })
            .forceTelekinesis()
            .push()

        return true
    }

    /** Returns false if the player didn't have enough to take. */
    fun take(player: Player, category: EnvoyCategory, type: EnvoyItemType, amount: Int): Boolean =
        InventoryTake.takeAllOrNothing(player, amount) { matches(category, type, it) }

    /** Queues items for an offline player, cashed in by [grantPending] on join. */
    fun adjustToGet(
        player: OfflinePlayer,
        category: EnvoyCategory,
        type: EnvoyItemType,
        amount: Int
    ) {
        val key = toGetKey(category, type) ?: return
        player.profile.addPending(key, amount)
    }

    /** Hands over everything queued for a player, and clears the queue. */
    fun grantPending(player: Player) {
        val keys = categories().flatMap { category ->
            EnvoyItemType.entries.mapNotNull { type -> toGetKey(category, type)?.let { Triple(category, type, it) } }
        }

        for ((category, type, key) in keys) {
            val pending = player.profile.takePending(key)

            if (pending > 0) {
                give(player, category, type, pending)
                notifyReceived(player, category, type, pending)
            }
        }
    }

    private fun notifyReceived(player: Player, category: EnvoyCategory, type: EnvoyItemType, pending: Int) {
        player.sendMessage(
            plugin.langYml.getMessage("offline-envoy-items-received")
                .replace(oldValue = "%amount%", newValue = pending.toString())
                .replace(
                    oldValue = "%item%",
                    newValue = itemFor(category, type)?.itemMeta?.displayName ?: type.token
                )
                .withEnvoyPlaceholders(category)
        )
    }
}
