package wiki.ecohub.ecocrates.api.key

import org.bukkit.inventory.ItemStack

/** A key from the `keys/` folder, shared by every crate that names it. */
interface Key {
    /** The id, from the file name. */
    val id: String

    /** The key item's name with colour codes stripped. */
    val name: String

    /** The key item's display name. */
    val displayName: String

    /** If players can send this key to each other with `/crates send`. */
    val isTradeable: Boolean

    /** If the key item is another plugin's item, which EcoCrates leaves as it is. */
    val isCustomItem: Boolean

    /** The formatted lore EcoCrates adds to the key item. */
    val lore: List<String>

    /** A copy of the physical key item. */
    val item: ItemStack
}
