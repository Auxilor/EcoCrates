package wiki.ecohub.ecocrates.envoys.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe

/**
 * An envoy's start flare: an item that starts the envoy when used.
 *
 * [resetsSchedule] If starting the envoy this way restarts its scheduled timer.
 */
class EnvoyFlare(
    val categoryId: String,
    private val registered: EnvoyItem,
    val cooldownTicks: Int,
    val resetsSchedule: Boolean,
    val price: ConfiguredPrice
) {
    val item: ItemStack
        get() = registered.item

    val recipe: CraftingRecipe?
        get() = registered.recipe

    val toGetKey: PersistentDataKey<Int>
        get() = registered.toGetKey

    fun matches(itemStack: ItemStack?): Boolean = registered.matches(itemStack)

    override fun toString() = "EnvoyFlare{category=$categoryId}"
}
