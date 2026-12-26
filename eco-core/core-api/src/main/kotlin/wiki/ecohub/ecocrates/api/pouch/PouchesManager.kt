package wiki.ecohub.ecocrates.api.pouch

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** The loaded pouches, and giving, taking and opening them. */
interface PouchesManager {
    /**
     * Get every loaded pouch.
     *
     * @return The pouches.
     */
    fun getPouches(): Collection<Pouch>

    /**
     * Get a pouch by id.
     *
     * @param id The pouch id.
     * @return The pouch, or null if none has that id.
     */
    fun getPouch(id: String): Pouch?

    /** How many times [player] has opened [pouch]. */
    fun getOpens(player: OfflinePlayer, pouch: Pouch): Int

    /** Gives [amount] pouch items to [player], as `/ecocrates give ... pouch` does. */
    fun give(player: Player, pouch: Pouch, amount: Int)

    /** Queues [amount] pouch items for [player]'s next join, as `/ecocrates giveoffline` does. */
    fun queue(player: OfflinePlayer, pouch: Pouch, amount: Int)

    /**
     * Takes [amount] pouch items from [player], all or nothing, as `/ecocrates take` does.
     *
     * @return False if [player] had too few.
     */
    fun take(player: Player, pouch: Pouch, amount: Int): Boolean

    /**
     * Opens the pouch [player] holds in their main hand, as using it does: checks the permission,
     * conditions and price, then takes one. Fires `PouchOpenEvent` per pick.
     */
    fun openHeld(player: Player)

    /** Opens the preview menu of [pouch]. */
    fun preview(player: Player, pouch: Pouch)
}
