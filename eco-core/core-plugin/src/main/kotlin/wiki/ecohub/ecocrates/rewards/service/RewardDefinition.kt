package wiki.ecohub.ecocrates.rewards.service

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.permissions.Permission
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.rules.chain.Chain

/** Everything a reward config sets, parsed once by the loader. */
class RewardDefinition(
    val display: RewardDisplay,
    val limits: RewardLimits,
    val weighting: RewardWeighting,
    val stats: RewardStats,
    val winEffects: Chain?
)

/**
 * How a reward shows in menus and rolls.
 *
 * [lore] Raw lore lines, filled in per player.
 * [keepsLore] If [lore] is added below the item's own lore rather than replacing it.
 */
class RewardDisplay(
    val displayName: String,
    val baseItem: ItemStack,
    val lore: List<String>,
    val keepsLore: Boolean
)

/** How often a reward can be won. A [maxWins] or [maxPerOpen] of 0 or less means no limit. */
class RewardLimits(
    val maxWins: Int,
    val maxPerOpen: Int,
    val isBonusEligible: Boolean,
    val isRerollable: Boolean
)

/**
 * How likely a reward is.
 *
 * [weight] The configured weight expression, evaluated for a player.
 * [isMultiplied] If permission multipliers apply.
 */
class RewardWeighting(
    val weight: (Player) -> Double,
    val permission: Permission,
    val isMultiplied: Boolean
)

/** Where a reward's win counts are stored. */
class RewardStats(
    val winsKey: PersistentDataKey<Int>,
    val totalWinsKey: PersistentDataKey<Int>
)
