package wiki.ecohub.ecocrates.keys.service

import wiki.ecohub.ecocrates.api.key.Key
import wiki.ecohub.ecocrates.api.key.KeysManager
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** The API view of the loaded keys and key balances. */
class KeyCatalogue(
    private val all: () -> Collection<SharedKey>,
    private val find: (String) -> SharedKey?,
    private val openMenu: (Player) -> Unit
) : KeysManager {
    override fun getKeys(): Collection<Key> = all()

    override fun getKey(id: String): Key? = find(id)

    override fun getVirtualKeys(player: OfflinePlayer, key: Key): Int = find(key.id)?.getVirtualKeys(player) ?: 0

    override fun adjustVirtualKeys(player: OfflinePlayer, key: Key, amount: Int) {
        find(key.id)?.adjustVirtualKeys(player, amount)
    }

    override fun createItem(key: Key, owner: OfflinePlayer?): ItemStack =
        find(key.id)?.createItem(owner) ?: key.item

    override fun getKeysToGet(player: OfflinePlayer, key: Key): Int =
        find(key.id)?.getKeysToGet(player) ?: 0

    override fun queuePhysicalKeys(player: OfflinePlayer, key: Key, amount: Int) {
        find(key.id)?.queueKeys(player, amount)
    }

    override fun send(from: OfflinePlayer, to: OfflinePlayer, key: Key, amount: Int): Boolean {
        val shared = find(key.id)?.takeIf { it.isTradeable && it.getVirtualKeys(from) >= amount }

        shared?.adjustVirtualKeys(from, -amount)
        shared?.adjustVirtualKeys(to, amount)

        return shared != null
    }

    override fun openKeyMenu(player: Player) {
        openMenu(player)
    }
}
