package wiki.ecohub.ecocrates.api.crate

import org.bukkit.Location
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** The loaded crates, and opening them. */
interface CratesManager {
    /**
     * Get every loaded crate.
     *
     * @return The crates.
     */
    fun getCrates(): Collection<Crate>

    /**
     * Get a crate by id.
     *
     * @param id The crate id.
     * @return The crate, or null if none has that id.
     */
    fun getCrate(id: String): Crate?

    /**
     * Opens [crate] for [player] as `/crates open` and the key menu do: checks [method], the open
     * permission and open conditions, then takes the key or payment. Fires `CrateOpenEvent` per pick.
     */
    fun open(player: Player, crate: Crate, method: OpenMethodType)

    /**
     * Opens [crate] for [player] without checks or payment, as `/ecocrates forceopen` does.
     * Fires `CrateOpenEvent` per pick.
     *
     * @return If rolling started.
     */
    fun forceOpen(player: Player, crate: Crate): Boolean

    /** Opens every key [player] can pay for via [method] at once, as shift-right-clicking a placed crate does. */
    fun openAll(player: Player, crate: Crate, method: OpenMethodType, location: Location?)

    /** Opens the preview menu of [crate], as `/crates preview` does. */
    fun preview(player: Player, crate: Crate)

    /** How many times [player] has opened [crate]. Rerolls count as opens. */
    fun getOpens(player: OfflinePlayer, crate: Crate): Int

    /** The last player to win from [crate], or null if nobody has. */
    fun getLastWinner(crate: Crate): OfflinePlayer?

    /** The id of the reward the last winner won, or null if nobody has won yet. */
    fun getLastRewardId(crate: Crate): String?

    /** If [player] has a roll playing or an open in progress. */
    fun isOpening(player: Player): Boolean
}
