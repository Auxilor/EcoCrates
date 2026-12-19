package wiki.ecohub.ecocrates.api.envoy

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** The loaded envoys, the running envoy and its spawn points. */
interface EnvoysManager {
    /** The saved spawn points. */
    val points: EnvoyPointsManager

    /**
     * Get every loaded envoy.
     *
     * @return The envoys.
     */
    fun getCategories(): Collection<EnvoyCategory>

    /**
     * Get an envoy by id.
     *
     * @param id The envoy id.
     * @return The envoy, or null if none has that id.
     */
    fun getCategory(id: String): EnvoyCategory?

    /** The running envoy, or null if none is running. */
    fun getActive(): EnvoyCategory?

    /** The crates of the running envoy still to collect. */
    fun getRemainingCrates(): Int

    /** Ticks until [category]'s schedule next starts it, or null if it has no schedule. */
    fun getTicksUntilStart(category: EnvoyCategory): Int?

    /** How many crates [player] has collected in the running envoy. */
    fun getCollected(player: OfflinePlayer): Int

    /**
     * Starts [category], as `/ecocrates envoy start` does, then runs [onResult] once it has started
     * or failed to. Fails if an envoy is running.
     */
    fun start(category: EnvoyCategory, onResult: (Boolean) -> Unit)

    /** Ends the running envoy, as `/ecocrates envoy end` does. */
    fun end()

    /**
     * Gives [amount] of [category]'s flare or compass, as `/ecocrates give ... envoy` does.
     *
     * @return False if the item is not enabled.
     */
    fun giveItem(player: Player, category: EnvoyCategory, type: EnvoyItemType, amount: Int): Boolean
}
