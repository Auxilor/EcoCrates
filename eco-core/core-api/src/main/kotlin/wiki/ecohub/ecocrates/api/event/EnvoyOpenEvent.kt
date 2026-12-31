package wiki.ecohub.ecocrates.api.event

import wiki.ecohub.ecocrates.api.envoy.EnvoyCategory
import wiki.ecohub.ecocrates.api.envoy.EnvoyRarity
import wiki.ecohub.ecocrates.api.reward.Reward
import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired when a player collects an envoy crate, after the reward has been
 * rolled but before it is given, so listeners can swap it.
 *
 * @property player The player collecting the crate.
 * @property category The envoy.
 * @property rarity The rarity of the crate.
 * @property reward The reward to give.
 * @property location Where the crate was.
 */
class EnvoyOpenEvent(
    val player: Player,
    val category: EnvoyCategory,
    val rarity: EnvoyRarity,
    var reward: Reward,
    val location: Location
) : Event() {
    override fun getHandlers(): HandlerList = handlerListInstance

    /** Holds the handler list. */
    companion object {
        private val handlerListInstance = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerListInstance
    }
}
