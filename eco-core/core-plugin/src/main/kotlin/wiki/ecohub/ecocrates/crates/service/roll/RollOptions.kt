package wiki.ecohub.ecocrates.crates.service.roll

import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.open.OpenContext
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrate
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import org.bukkit.Location
import org.bukkit.entity.Player

/**
 * What a [RollFactory] needs to make one roll.
 *
 * [rewards] Every reward the roll shows, the first being [reward].
 * [context] Where and how the open happens.
 * [environment] The plugin services a roll uses.
 */
class RollOptions(
    val rewards: List<Reward>,
    val source: RewardSource,
    val player: Player,
    val context: OpenContext,
    val isReroll: Boolean,
    val environment: RollEnvironment
) {
    /** The roll's main reward. */
    val reward: Reward
        get() = rewards.first()

    val location: Location
        get() = context.location

    val method: OpenMethod
        get() = context.method

    val placedCrate: PlacedCrate?
        get() = context.placedCrate

    /** Where the rewards sit in their open. Set by the open session before the roll is created. */
    var pickContext: RollPickContext = RollPickContext.DEFAULT
        internal set
}
