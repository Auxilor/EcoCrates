package wiki.ecohub.ecocrates.api.event

import wiki.ecohub.ecocrates.api.crate.Crate
import wiki.ecohub.ecocrates.api.reward.Reward
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * Fired for each pick of a crate open when the roll finishes, just before the reward is given.
 *
 * [reward] can be swapped.
 *
 * @param player The player who opened the crate.
 * @property crate The crate opened.
 * @property reward The reward to give.
 * @property pick The pick this event describes.
 */
class CrateRewardEvent @JvmOverloads constructor(
    player: Player,
    override val crate: Crate,
    var reward: Reward,
    override val pick: PickInfo = PickInfo.FIRST
) : PlayerEvent(player), PickEvent, CrateEvent {
    override fun getHandlers(): HandlerList = Companion.handlers

    /** Holds the handler list. */
    companion object {
        private val handlers = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList() = handlers
    }
}
