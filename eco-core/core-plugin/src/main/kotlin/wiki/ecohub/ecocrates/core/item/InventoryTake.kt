package wiki.ecohub.ecocrates.core.item

import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** All-or-nothing removal of matching items from a player's inventory. */
object InventoryTake {
    /**
     * Removes [amount] items matching [matches], or nothing at all if the
     * player holds fewer than that.
     *
     * @return Whether the items were taken.
     */
    fun takeAllOrNothing(player: Player, amount: Int, matches: (ItemStack) -> Boolean): Boolean {
        val toTake = amount.coerceAtLeast(1)
        val matching = player.inventory.contents.filterNotNull().filter(matches)
        val canTake = matching.sumOf { it.amount } >= toTake

        if (canTake) {
            var remaining = toTake

            for (item in matching.asSequence().takeWhile { remaining > 0 }) {
                val removed = minOf(a = remaining, b = item.amount)
                item.amount -= removed

                if (item.amount == 0) {
                    item.type = Material.AIR
                }

                remaining -= removed
            }
        }

        return canTake
    }
}
