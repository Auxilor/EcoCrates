package wiki.ecohub.ecocrates.api.key

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** The loaded keys, virtual key balances and physical keys. */
interface KeysManager {
    /**
     * Get every loaded key.
     *
     * @return The keys.
     */
    fun getKeys(): Collection<Key>

    /**
     * Get a key by id.
     *
     * @param id The key id.
     * @return The key, or null if none has that id.
     */
    fun getKey(id: String): Key?

    /**
     * Get how many virtual keys a player has.
     *
     * @param player The player.
     * @param key The key.
     * @return The virtual key balance.
     */
    fun getVirtualKeys(player: OfflinePlayer, key: Key): Int

    /** Adds [amount] virtual keys, or takes them when negative, as `/ecocrates give ... virtual` does. */
    fun adjustVirtualKeys(player: OfflinePlayer, key: Key, amount: Int)

    /** A physical key, tagged with [owner] when `track-player-keys` is on. */
    fun createItem(key: Key, owner: OfflinePlayer?): ItemStack

    /** The physical keys owed to [player], handed over on their next join. */
    fun getKeysToGet(player: OfflinePlayer, key: Key): Int

    /** Queues [amount] physical keys for [player]'s next join, as `/ecocrates giveoffline` does. */
    fun queuePhysicalKeys(player: OfflinePlayer, key: Key, amount: Int)

    /**
     * Moves [amount] virtual keys of a tradeable [key] from [from] to [to], as `/crates send` does.
     *
     * @return False if the key is not tradeable or [from] has too few.
     */
    fun send(from: OfflinePlayer, to: OfflinePlayer, key: Key, amount: Int): Boolean

    /** Opens the `/crates keys` menu. */
    fun openKeyMenu(player: Player)
}
