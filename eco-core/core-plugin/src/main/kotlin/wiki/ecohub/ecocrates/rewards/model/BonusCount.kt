package wiki.ecohub.ecocrates.rewards.model

/**
 * How a list of bonus chances is rolled into a number of bonus rewards.
 */
enum class BonusChanceMode {
    /** One roll, every chance above it is a bonus reward. */
    OVERALL,

    /** Chances are rolled in order, stopping at the first miss. */
    CHAINED,

    /** Every chance is rolled on its own. */
    INDEPENDENT;

    companion object {
        /**
         * Find a mode by name, ignoring case.
         *
         * @param value The name to look up.
         * @return The mode, or null if [value] is null or unknown.
         */
        fun parse(value: String?): BonusChanceMode? =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
    }
}

/**
 * Works out how many bonus rewards a list of chances gives.
 */
object BonusCount {
    private const val MAX_CHANCE = 100.0

    /**
     * Count the bonus rewards won.
     *
     * @param chances Percentage chances, clamped to 0..100.
     * @param mode How the chances are rolled.
     * @param roll Returns a value in [0, 100). A hit is a roll below the chance.
     * @return The number of bonus rewards.
     */
    fun count(chances: List<Double>, mode: BonusChanceMode, roll: () -> Double): Int {
        val clamped = chances.map { it.coerceIn(minimumValue = 0.0, maximumValue = MAX_CHANCE) }

        if (clamped.isEmpty()) {
            return 0
        }

        return when (mode) {
            BonusChanceMode.OVERALL -> {
                val rolled = roll()
                clamped.count { it > rolled }
            }

            BonusChanceMode.CHAINED -> {
                clamped.takeWhile { roll() < it }.size
            }

            BonusChanceMode.INDEPENDENT -> {
                clamped.count { roll() < it }
            }
        }
    }
}
