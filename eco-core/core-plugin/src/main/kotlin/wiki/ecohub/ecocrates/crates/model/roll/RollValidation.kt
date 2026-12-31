package wiki.ecohub.ecocrates.crates.model.roll

/** A resolved roll ID, plus a warning to log if the configured one had to be replaced. */
data class RollResolution(
    val id: String,
    val warning: String?
)

/** Picks the roll a source will actually use, falling back to [FALLBACK_ROLL] on bad config. */
object RollValidation {
    const val FALLBACK_ROLL = "csgo"

    /**
     * For sources limited to GUI rolls, such as pouches.
     *
     * @param requested The roll ID the source asked for.
     * @param isGuiRoll Whether the roll with that ID is a GUI roll, or null if no such roll exists.
     */
    fun resolveGuiRoll(requested: String, isGuiRoll: (String) -> Boolean?): RollResolution =
        when (isGuiRoll(requested)) {
            true -> RollResolution(requested, null)
            false -> RollResolution(
                id = FALLBACK_ROLL,
                warning = "uses non-GUI roll '$requested', falling back to $FALLBACK_ROLL"
            )
            null -> RollResolution(
                id = FALLBACK_ROLL,
                warning = "uses unknown roll '$requested', falling back to $FALLBACK_ROLL"
            )
        }
}
