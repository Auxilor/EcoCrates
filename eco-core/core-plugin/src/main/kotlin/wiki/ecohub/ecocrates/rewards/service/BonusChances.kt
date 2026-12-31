package wiki.ecohub.ecocrates.rewards.service

import wiki.ecohub.ecocrates.rewards.model.BonusChanceMode
import wiki.ecohub.ecocrates.rewards.model.BonusCount
import org.bukkit.entity.Player
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.ui.placeholder.placeholderContext
import java.util.concurrent.ThreadLocalRandom

/**
 * Bonus chance expressions, evaluated per player.
 *
 * [expressions] are the chance expressions, as percentages.
 */
class BonusChances(val expressions: List<String>) {
    /** The most bonus rewards one open can give. */
    val maxBonuses: Int
        get() = expressions.size

    val isEmpty: Boolean
        get() = expressions.isEmpty()

    /**
     * Evaluate every expression for a player.
     *
     * @param player The player.
     * @return The chances, with non-finite results as 0.
     */
    fun evaluate(player: Player): List<Double> = expressions.map { expression ->
        evaluateExpression(expression, placeholderContext(player = player)).takeIf { it.isFinite() } ?: 0.0
    }

    /**
     * Roll the bonus reward count for a player.
     *
     * @param player The player.
     * @param mode How the chances are rolled.
     * @return The number of bonus rewards.
     */
    fun count(player: Player, mode: BonusChanceMode): Int =
        BonusCount.count(evaluate(player), mode) { ThreadLocalRandom.current().nextDouble(MAX_ROLL) }

    /**
     * Check if the chances are plain numbers that are not in descending order, which the
     * overall mode sorts.
     *
     * @param mode How the chances are rolled.
     * @return If the chances are out of order for [mode].
     */
    fun isUnsortedFor(mode: BonusChanceMode): Boolean {
        val values = expressions.map { it.trim().toDoubleOrNull() }

        return mode == BonusChanceMode.OVERALL
            && values.all { it != null }
            && !isDescending(values.filterNotNull())
    }

    companion object {
        private const val MAX_ROLL = 100.0

        /**
         * Check that values never increase.
         *
         * @param values The values.
         * @return If each value is at most the one before it.
         */
        fun isDescending(values: List<Double>): Boolean =
            values.zipWithNext().all { (first, second) -> first >= second }
    }
}
