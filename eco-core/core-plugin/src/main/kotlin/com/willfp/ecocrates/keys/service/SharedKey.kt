package com.willfp.ecocrates.keys.service

import org.bukkit.ChatColor
import org.bukkit.OfflinePlayer
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe
import java.util.Objects

/**
 * A key from the `keys/` folder, shared by every crate that names it: the physical item, the
 * virtual key balance and the key's slot in `/crates keys`.
 */
class SharedKey(
    override val id: String,
    private val appearance: KeyAppearance,
    private val storage: KeyStorage,
    val menu: KeyMenuSettings,
    private val owners: KeyOwnerTag
) : KRegistrable {
    val isCustomItem: Boolean
        get() = appearance.isCustomItem

    val isTradeable: Boolean
        get() = appearance.isTradeable

    val lore: List<String>
        get() = appearance.lore

    val displayName: String = appearance.item.getItem().itemMeta?.displayName ?: id

    val name: String = ChatColor.stripColor(displayName) ?: id

    val item: ItemStack
        get() = appearance.item.getItem().clone()

    val recipe: CraftingRecipe?
        get() = appearance.recipe

    /** Where the physical keys owed to an offline player are counted. */
    val toGetKey: PersistentDataKey<Int>
        get() = storage.toGet

    /** A physical key, tagged with [owner] when key tracking is on. */
    fun createItem(owner: OfflinePlayer? = null): ItemStack = owners.tag(item, owner)

    fun matches(itemStack: ItemStack?): Boolean = itemStack != null && appearance.item.matches(itemStack)

    fun adjustVirtualKeys(player: OfflinePlayer, amount: Int) {
        player.profile.write(storage.virtualKeys, player.profile.read(storage.virtualKeys) + amount)
    }

    fun getVirtualKeys(player: OfflinePlayer): Int = player.profile.read(storage.virtualKeys)

    override fun equals(other: Any?): Boolean = other is SharedKey && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)

    override fun toString(): String = "SharedKey{id=$id}"

    override fun getID(): String = id
}
