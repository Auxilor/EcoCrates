package wiki.ecohub.ecocrates.api.event

import wiki.ecohub.ecocrates.api.reward.Reward
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * Fired when a player's weight for a reward is worked out, before permission multipliers.
 *
 * Listeners can change [weight].
 *
 * @param player The player.
 * @property reward The reward.
 * @property weight The weight.
 */
class RewardWeightEvent(
    player: Player,
    val reward: Reward,
    var weight: Double
) : PlayerEvent(player) {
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
