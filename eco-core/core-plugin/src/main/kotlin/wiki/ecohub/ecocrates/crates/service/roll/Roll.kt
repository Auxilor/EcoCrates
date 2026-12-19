package wiki.ecohub.ecocrates.crates.service.roll

import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrate
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import org.bukkit.Location
import org.bukkit.entity.Player

interface Roll {
    /**
     * The reward that will be given.
     */
    val reward: Reward

    /**
     * All rewards that will be given, the first being [reward].
     */
    val rewards: List<Reward>
        get() = listOf(reward)

    /**
     * The player.
     */
    val player: Player

    /**
     * The reward source being opened: a crate or a pouch.
     */
    val source: RewardSource

    /**
     * The location.
     */
    val location: Location

    /**
     * If the roll is a reroll.
     */
    @Suppress("U003")
    val isReroll: Boolean

    /**
     * The open method
     */
    val method: OpenMethod

    /**
     * The placed crate this roll is happening at, if any. Lets physical rolls
     * line up with where the crate's preview hologram/item normally sits.
     */
    val placedCrate: PlacedCrate?
        get() = null

    /**
     * Called on start - once the player begins opening the crate.
     */
    fun roll()

    /**
     * Tick the roll.
     *
     * @param tick The current tick.
     */
    fun tick(tick: Int)

    /**
     * Get if the crate should continue ticking,
     * if this returns false then the roll is finished,
     * and onFinish will be called, rewards will be given, etc.
     *
     * @param tick The current tick.
     * @return If ticking should continue.
     */
    fun shouldContinueTicking(tick: Int): Boolean

    /**
     * Called once the crate is finished, useful if the
     * roll has an inventory as it can then be closed.
     */
    fun onFinish()
}
