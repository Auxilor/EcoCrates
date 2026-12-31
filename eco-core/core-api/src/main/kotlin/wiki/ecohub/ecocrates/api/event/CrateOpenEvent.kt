package wiki.ecohub.ecocrates.api.event

import wiki.ecohub.ecocrates.api.crate.Crate
import wiki.ecohub.ecocrates.api.crate.OpenMethodType
import wiki.ecohub.ecocrates.api.reward.Reward
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * Fired for each pick of a crate open, before the reward is given.
 *
 * Cancelling stops this pick; [reward] can be swapped.
 *
 * @param player The player opening the crate.
 * @property crate The crate being opened.
 * @property method How the open was paid for.
 * @property reward The reward picked.
 * @property isReroll If the pick comes from a reroll.
 * @property pick The pick this event describes.
 */
class CrateOpenEvent @JvmOverloads constructor(
    player: Player,
    override val crate: Crate,
    val method: OpenMethodType,
    var reward: Reward,
    val isReroll: Boolean,
    override val pick: PickInfo = PickInfo.FIRST
) : PlayerEvent(player), PickEvent, CrateEvent, Cancellable {
    private var cancelled = false

    override fun isCancelled() = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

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
