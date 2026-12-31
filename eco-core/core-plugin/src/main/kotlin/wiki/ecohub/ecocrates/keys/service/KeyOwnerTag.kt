package wiki.ecohub.ecocrates.keys.service

import org.bukkit.OfflinePlayer
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.EcoPlugin

/** Tags a physical key with the player it was given to, when `track-player-keys` is on. */
class KeyOwnerTag(private val plugin: EcoPlugin) {
    fun tag(itemStack: ItemStack, owner: OfflinePlayer?): ItemStack {
        val meta = itemStack.itemMeta

        if (owner != null && meta != null && plugin.configYml.getBool("track-player-keys")) {
            meta.persistentDataContainer.set(
                plugin.namespacedKeyFactory.create("player"),
                PersistentDataType.STRING,
                owner.uniqueId.toString()
            )
            itemStack.itemMeta = meta
        }

        return itemStack
    }
}
