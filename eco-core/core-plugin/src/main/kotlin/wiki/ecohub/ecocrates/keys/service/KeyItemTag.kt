package wiki.ecohub.ecocrates.keys.service

import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.fast

/** Reads and writes the ID of the key a physical key item belongs to. */
class KeyItemTag(
    private val plugin: EcoPlugin,
    private val findKey: (String) -> SharedKey?
) {
    private val keyId by lazy { plugin.createNamespacedKey("key_id") }

    fun readId(itemStack: ItemStack): String? =
        itemStack.fast().persistentDataContainer.get(keyId, PersistentDataType.STRING)

    fun read(itemStack: ItemStack): SharedKey? = readId(itemStack)?.let(findKey)

    fun write(itemStack: ItemStack, id: String) {
        itemStack.fast().persistentDataContainer.set(keyId, PersistentDataType.STRING, id)
    }
}
