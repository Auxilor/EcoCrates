package wiki.ecohub.ecocrates.rewards.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PendingRewardEntryTest {
    @Test
    fun `two-part entry is a crate`() {
        assertEquals(
            expected = PendingRewardEntry(sourceType = "crate", sourceId = "demo", rewardId = "diamond_sword"),
            actual = PendingRewardEntry.parse("demo:diamond_sword")
        )
    }

    @Test
    fun `three-part entry keeps type`() {
        assertEquals(
            expected = PendingRewardEntry(sourceType = "pouch", sourceId = "mining", rewardId = "1000_coins"),
            actual = PendingRewardEntry.parse("pouch:mining:1000_coins")
        )
    }

    @Test
    fun `serialize round trips`() {
        val entry = PendingRewardEntry(sourceType = "pouch", sourceId = "mining", rewardId = "bedrock")
        assertEquals(expected = entry, actual = PendingRewardEntry.parse(entry.serialize()))
    }

    @Test
    fun `malformed entries are rejected`() {
        assertNull(PendingRewardEntry.parse(""))
        assertNull(PendingRewardEntry.parse("justone"))
        assertNull(PendingRewardEntry.parse("a:b:c:d"))
        assertNull(PendingRewardEntry.parse(":reward"))
        assertNull(PendingRewardEntry.parse("pouch::reward"))
    }
}
