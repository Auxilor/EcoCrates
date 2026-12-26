package wiki.ecohub.ecocrates.core.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.builder.ItemStackBuilder

/**
 * Apply the display name set at [path] in [config], if any.
 *
 * The name key wins over a `name:"..."` set inline in the item lookup string.
 * When no name is set the item is returned unchanged.
 *
 * @param config The config holding the item section.
 * @param path The path of the name, `name` by default.
 * @return The named item, or this item when no name is set.
 */
internal fun ItemStack.withConfigName(config: Config, path: String = "name"): ItemStack {
    val name = config.getStringOrNull(path) ?: return this
    return ItemStackBuilder(this).setDisplayName(name).build()
}
