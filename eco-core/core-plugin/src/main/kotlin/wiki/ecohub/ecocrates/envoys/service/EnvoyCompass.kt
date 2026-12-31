package wiki.ecohub.ecocrates.envoys.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe

/** An envoy's compass: an item that shows the envoy's nearest crates on the locator bar for a while. */
class EnvoyCompass(
    val categoryId: String,
    private val registered: EnvoyItem,
    val cooldownTicks: Int,
    private val tracking: CompassTracking,
    val price: ConfiguredPrice
) {
    val durationTicks: Int
        get() = tracking.durationTicks

    val maxTracked: Int
        get() = tracking.maxTracked

    val range: Int
        get() = tracking.range

    val item: ItemStack
        get() = registered.item

    val recipe: CraftingRecipe?
        get() = registered.recipe

    val toGetKey: PersistentDataKey<Int>
        get() = registered.toGetKey

    fun matches(itemStack: ItemStack?): Boolean = registered.matches(itemStack)

    override fun toString() = "EnvoyCompass{category=$categoryId}"
}

/**
 * What a compass tracks.
 *
 * [range] The furthest crate shown, in blocks, or 0 or less for any distance.
 */
class CompassTracking(
    val durationTicks: Int,
    val maxTracked: Int,
    val range: Int
)
