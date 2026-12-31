package wiki.ecohub.ecocrates.api.reward

import org.bukkit.inventory.ItemStack

/**
 * A reward from the `rewards/` folder. [maxWins] and [maxPerOpen] of 0 or less mean no limit.
 */
interface Reward {
    /** The id, from the file name. */
    val id: String

    /** The formatted name. */
    val name: String

    /** The formatted display item name. */
    val displayName: String

    /** The most times one player can win this reward. */
    val maxWins: Int

    /** The most times this reward can be picked in one open. */
    val maxPerOpen: Int

    /** If the reward can be a bonus pick. */
    val isBonusEligible: Boolean

    /** If the reward can be rerolled. */
    val isRerollable: Boolean

    /** A copy of the display item, without player-specific lore. */
    val displayItem: ItemStack
}
