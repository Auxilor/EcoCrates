package wiki.ecohub.ecocrates.rewards.model

import wiki.ecohub.ecocrates.rewards.service.SourceType

private const val PART_COUNT = 3

/**
 * One queued offline reward, stored as `type:sourceId:rewardId`. Entries
 * written before typed sources existed are `crateId:rewardId` and are read
 * back as crates.
 */
data class PendingRewardEntry(
    val sourceType: String,
    val sourceId: String,
    val rewardId: String
) {
    fun serialize(): String = "$sourceType:$sourceId:$rewardId"

    companion object {
        fun parse(raw: String): PendingRewardEntry? {
            val parts = raw.split(':')

            if (parts.any { it.isEmpty() }) {
                return null
            }

            return when (parts.size) {
                2 -> PendingRewardEntry(sourceType = SourceType.CRATE.id, sourceId = parts[0], rewardId = parts[1])
                PART_COUNT -> PendingRewardEntry(sourceType = parts[0], sourceId = parts[1], rewardId = parts[2])
                else -> null
            }
        }
    }
}
