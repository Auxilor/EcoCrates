package wiki.ecohub.ecocrates.api.pouch

import org.bukkit.inventory.ItemStack

/** A pouch from the `pouches/` folder: an item that opens like a crate when used. */
interface Pouch {
    /** The id, from the file name. */
    val id: String

    /** The formatted name. */
    val name: String

    /** The formatted rarity. */
    val rarity: String

    /** The ids of the rewards this pouch can give, in config order, leaving out unknown ones. */
    val rewardIds: List<String>

    /** The id of the GUI roll animation. */
    val rollId: String

    /** The permission node for opening this pouch. */
    val permissionNode: String

    /** If shift-using the pouch opens its preview instead. */
    val previewOnShift: Boolean

    /** A copy of the pouch item. */
    val pouchItem: ItemStack
}
