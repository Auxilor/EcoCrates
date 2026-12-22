package wiki.ecohub.ecocrates.rewards.service

/** Looks up a loaded reward source by its type and ID. */
class RewardSources(
    private val findCrate: (String) -> RewardSource?,
    private val findPouch: (String) -> RewardSource?
) {
    fun resolve(sourceType: String, id: String): RewardSource? =
        when (sourceType) {
            SourceType.CRATE.id -> findCrate(id)
            SourceType.POUCH.id -> findPouch(id)
            else -> null
        }
}
