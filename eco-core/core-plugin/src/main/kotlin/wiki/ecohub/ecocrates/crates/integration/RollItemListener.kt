package wiki.ecohub.ecocrates.crates.integration

import wiki.ecohub.ecocrates.crates.service.placed.CrateDisplayItems
import wiki.ecohub.ecocrates.crates.service.roll.RollItems
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryPickupItemEvent
import org.bukkit.event.world.ChunkLoadEvent

/**
 * Keeps crate item entities under the plugin's control: removes roll display
 * items left behind by a previous server session, for the chunks that the
 * enable-time sweep could not reach, and stops containers taking either a roll
 * item or a placed crate display item, both of which carry a real reward
 * ItemStack and ignore the pickup delay that keeps players off them.
 */
class RollItemListener(
    private val rollItems: RollItems,
    private val displayItems: CrateDisplayItems
) : Listener {
    @EventHandler
    fun onChunkLoad(event: ChunkLoadEvent) {
        event.chunk.entities
            .filter { rollItems.isOrphaned(it) }
            .forEach { it.remove() }
    }

    @EventHandler
    fun onContainerPickup(event: InventoryPickupItemEvent) {
        if (rollItems.isRollItem(event.item) || displayItems.isDisplayItem(event.item)) {
            event.isCancelled = true
        }
    }
}
