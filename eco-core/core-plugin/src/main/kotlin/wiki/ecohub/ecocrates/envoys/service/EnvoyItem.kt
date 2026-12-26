package wiki.ecohub.ecocrates.envoys.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe

/**
 * The registered item behind an envoy's start flare or compass.
 *
 * [toGetKey] Where the items owed to an offline player are counted.
 */
class EnvoyItem(
    private val testableItem: TestableItem,
    val recipe: CraftingRecipe?,
    val toGetKey: PersistentDataKey<Int>
) {
    val item: ItemStack
        get() = testableItem.getItem().clone()

    fun matches(itemStack: ItemStack?): Boolean =
        itemStack != null && testableItem.matches(itemStack)
}
