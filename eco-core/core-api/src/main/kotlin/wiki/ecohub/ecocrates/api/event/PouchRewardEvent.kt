package wiki.ecohub.ecocrates.api.event

import wiki.ecohub.ecocrates.api.pouch.Pouch
import wiki.ecohub.ecocrates.api.reward.Reward
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** Fired when a pouch roll finishes, just before [reward] is given. */
class PouchRewardEvent @JvmOverloads constructor(
    player: Player,
    /** The pouch opened. */
    val pouch: Pouch,
    /** The reward to give. */
    var reward: Reward,
    override val pick: PickInfo = PickInfo.FIRST
) : PlayerEvent(player), PickEvent {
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
