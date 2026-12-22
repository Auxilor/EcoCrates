package wiki.ecohub.ecocrates.crates.service.roll

import wiki.ecohub.core.registry.Registrable

/**
 * Makes one kind of roll animation, picked by a crate's or pouch's `roll` ID.
 *
 * @property id The `roll` ID.
 * @property create Makes one roll.
 * @property isGuiRoll Whether this roll runs entirely in an inventory GUI, so it needs no world location.
 * @param rewardLimit Reads the most rewards one open of this roll can give. [Int.MAX_VALUE] means unlimited.
 */
class RollFactory(
    val id: String,
    val create: (RollOptions) -> Roll,
    val isGuiRoll: Boolean = false,
    private val rewardLimit: () -> Int
) : Registrable {
    /** The most rewards one open of this roll can give. */
    val maxRewards: Int
        get() = rewardLimit()

    override fun getID(): String = id
}
