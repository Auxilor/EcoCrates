package wiki.ecohub.ecocrates.pouches.service

import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.EcoPlugin

/** Reads and writes the ID of the pouch an item is. */
class PouchItemTag(private val plugin: EcoPlugin) {
    private val pouchIdKey by lazy { plugin.namespacedKeyFactory.create("pouch_id") }

    fun read(itemStack: ItemStack?): String? =
        itemStack?.itemMeta?.run { persistentDataContainer.get(pouchIdKey, PersistentDataType.STRING) }

    fun write(itemStack: ItemStack, pouchId: String) {
        val meta = itemStack.itemMeta ?: return
        meta.persistentDataContainer.set(pouchIdKey, PersistentDataType.STRING, pouchId)
        itemStack.itemMeta = meta
    }
}
