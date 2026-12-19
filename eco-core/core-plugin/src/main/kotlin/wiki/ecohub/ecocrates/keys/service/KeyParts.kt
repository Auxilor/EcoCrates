package wiki.ecohub.ecocrates.keys.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe

/**
 * The physical key item.
 *
 * [isCustomItem] If [item] is another plugin's item, which the key display leaves alone.
 */
class KeyAppearance(
    val item: TestableItem,
    val isCustomItem: Boolean,
    val isTradeable: Boolean,
    val lore: List<String>,
    val recipe: CraftingRecipe?
)

/** Where a key's balances are stored. */
class KeyStorage(
    val virtualKeys: PersistentDataKey<Int>,
    val toGet: PersistentDataKey<Int>
)

/** A key's slot in `/crates keys`, read from its `keygui` section. */
class KeyMenuSettings(
    val isEnabled: Boolean,
    val page: Int,
    val position: Pair<Int, Int>,
    val icon: ItemStack,
    val lore: List<String>,
    val clicks: KeyMenuClicks
)

/** What clicking a key's `/crates keys` slot does, on the crate [crateId]. */
class KeyMenuClicks(
    val crateId: String,
    val leftClickOpens: Boolean,
    val rightClickPreviews: Boolean,
    val shiftRightOpensAll: Boolean,
    val shiftLeftMessage: List<String>
)
