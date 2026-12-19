package wiki.ecohub.ecocrates.pouches.service

import wiki.ecohub.ecocrates.core.item.InventoryTake
import wiki.ecohub.ecocrates.core.persistence.addPending
import wiki.ecohub.ecocrates.core.persistence.takePending
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe

/**
 * The physical item for a pouch. Registered as the eco custom item
 * `ecocrates:pouch_<id>` so other plugins can look it up, tagged with the
 * pouch ID, with an optional crafting recipe and an offline to-get queue.
 *
 * [toGetKey] Where the pouches owed to an offline player are counted.
 */
class PouchItem(
    private val pouchId: String,
    private val testableItem: TestableItem,
    val recipe: CraftingRecipe?,
    private val toGetKey: PersistentDataKey<Int>,
    private val lang: (String) -> String
) {
    val item: ItemStack
        get() = testableItem.getItem().clone()

    val displayName: String
        get() = item.itemMeta?.displayName ?: pouchId

    fun matches(itemStack: ItemStack?): Boolean =
        itemStack != null && testableItem.matches(itemStack)

    fun give(player: Player, amount: Int) {
        DropQueue(player)
            .addItems(List(amount.coerceAtLeast(1)) { item })
            .forceTelekinesis()
            .push()
    }

    /** All-or-nothing. */
    fun take(player: Player, amount: Int): Boolean =
        InventoryTake.takeAllOrNothing(player, amount) { matches(it) }

    /** Queues pouches for an offline player, handed over by [grantPending] on join. */
    fun adjustToGet(player: OfflinePlayer, amount: Int) {
        player.profile.addPending(toGetKey, amount)
    }

    fun grantPending(player: Player) {
        val pending = player.profile.takePending(toGetKey)

        if (pending <= 0) {
            return
        }

        give(player, pending)
        player.sendMessage(
            lang("offline-items-received")
                .replace(oldValue = "%amount%", newValue = pending.toString())
                .replace(oldValue = "%item%", newValue = displayName)
        )
    }
}
