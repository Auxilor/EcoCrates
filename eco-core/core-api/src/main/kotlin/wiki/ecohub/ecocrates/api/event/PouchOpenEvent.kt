package wiki.ecohub.ecocrates.api.event

import wiki.ecohub.ecocrates.api.pouch.Pouch
import wiki.ecohub.ecocrates.api.reward.Reward
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * Fired before a pouch is opened, before anything is paid or consumed.
 * Cancelling stops the open entirely; [reward] can be swapped.
 *
 * @param player The player opening the pouch.
 * @property pouch The pouch being opened.
 * @property reward The reward picked.
 * @property pick The pick this event describes.
 */
class PouchOpenEvent @JvmOverloads constructor(
    player: Player,
    val pouch: Pouch,
    var reward: Reward,
    override val pick: PickInfo = PickInfo.FIRST
) : PlayerEvent(player), PickEvent, Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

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
