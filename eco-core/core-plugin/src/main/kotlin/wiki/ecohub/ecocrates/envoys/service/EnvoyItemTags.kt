package wiki.ecohub.ecocrates.envoys.service

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.EcoPlugin

/** Reads and writes the envoy a start flare or compass item belongs to. */
class EnvoyItemTags(private val plugin: EcoPlugin) {
    private val flareKey by lazy { plugin.namespacedKeyFactory.create("envoy_flare") }

    private val compassKey by lazy { plugin.namespacedKeyFactory.create("envoy_compass") }

    fun flareCategoryId(itemStack: ItemStack): String? = read(itemStack, flareKey)

    fun compassCategoryId(itemStack: ItemStack): String? = read(itemStack, compassKey)

    fun setFlareCategoryId(itemStack: ItemStack, categoryId: String) {
        write(itemStack, flareKey, categoryId)
    }

    fun setCompassCategoryId(itemStack: ItemStack, categoryId: String) {
        write(itemStack, compassKey, categoryId)
    }

    fun isFlareFor(itemStack: ItemStack, categoryId: String): Boolean =
        flareCategoryId(itemStack).equals(categoryId, ignoreCase = true)

    fun isCompassFor(itemStack: ItemStack, categoryId: String): Boolean =
        compassCategoryId(itemStack).equals(categoryId, ignoreCase = true)

    private fun read(itemStack: ItemStack, key: NamespacedKey): String? =
        itemStack.itemMeta?.run { persistentDataContainer.get(key, PersistentDataType.STRING) }

    private fun write(itemStack: ItemStack, key: NamespacedKey, value: String) {
        val meta = itemStack.itemMeta ?: return
        meta.persistentDataContainer.set(key, PersistentDataType.STRING, value)
        itemStack.itemMeta = meta
    }
}
