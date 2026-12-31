package wiki.ecohub.ecocrates.crates.service.roll

import org.bukkit.Location
import org.bukkit.entity.Player
import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrate
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource

/** What a roll shows, who it is for and where it plays. */
interface RollSubject {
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
     * The open method
     */
    val method: OpenMethod

    /**
     * The placed crate this roll is happening at, if any. Lets physical rolls
     * line up with where the crate's preview hologram/item normally sits.
     */
    val placedCrate: PlacedCrate?
        get() = null
}
