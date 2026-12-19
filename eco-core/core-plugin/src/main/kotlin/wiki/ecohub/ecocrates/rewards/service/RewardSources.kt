package wiki.ecohub.ecocrates.rewards.service

/** Looks up a loaded reward source by its type and ID. */
class RewardSources(
    private val findCrate: (String) -> RewardSource?,
    private val findPouch: (String) -> RewardSource?
) {
    fun resolve(sourceType: String, id: String): RewardSource? =
        when (sourceType) {
            SourceTypes.CRATE -> findCrate(id)
            SourceTypes.POUCH -> findPouch(id)
            else -> null
        }
}
