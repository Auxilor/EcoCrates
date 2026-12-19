package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.crates.service.open.OpenPick
import org.bukkit.Location

/**
 * One pick to give.
 *
 * [amount] The number of rewards in the open.
 * [location] Where the finish effects run, or null for the player's location.
 * [runFinishEffects] If the finish effects run for this reward.
 */
class PickDelivery(
    val pick: OpenPick,
    val amount: Int,
    val location: Location?,
    val runFinishEffects: Boolean
)
