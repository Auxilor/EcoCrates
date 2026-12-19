package wiki.ecohub.ecocrates.envoys.model

import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EnvoyScheduleTest {
    @Test
    fun `no times or interval disabled`() {
        val schedule = EnvoySchedule(emptyList(), 0)
        assertFalse(schedule.isEnabled)
        assertFalse(schedule.isDueAt(now = LocalTime.of(12, 0), lastStart = null, ticksSinceLastStart = 100_000))
    }

    @Test
    fun `time start fires on minute`() {
        val schedule = EnvoySchedule(listOf("12:00", "18:30"), 0)
        assertTrue(schedule.isDueAt(now = LocalTime.of(12, 0, 41), lastStart = null, ticksSinceLastStart = 0))
        assertTrue(schedule.isDueAt(now = LocalTime.of(18, 30, 0), lastStart = null, ticksSinceLastStart = 0))
    }

    @Test
    fun `time start skips other minutes`() {
        val schedule = EnvoySchedule(listOf("12:00"), 0)
        assertFalse(schedule.isDueAt(now = LocalTime.of(12, 1), lastStart = null, ticksSinceLastStart = 0))
        assertFalse(schedule.isDueAt(now = LocalTime.of(11, 59, 59), lastStart = null, ticksSinceLastStart = 0))
    }

    @Test
    fun `time start fires once a minute`() {
        val schedule = EnvoySchedule(listOf("12:00"), 0)
        val lastStart = LocalTime.of(12, 0, 3)
        assertFalse(schedule.isDueAt(LocalTime.of(12, 0, 44), lastStart, 820))
    }

    @Test
    fun `malformed times ignored`() {
        val schedule = EnvoySchedule(listOf("banana", "25:99", "12:00"), 0)
        assertTrue(schedule.isEnabled)
        assertTrue(schedule.isDueAt(now = LocalTime.of(12, 0), lastStart = null, ticksSinceLastStart = 0))
    }

    /**
     * Interval would be long overdue, but times win, so nothing fires at 13:00.
     */
    @Test
    fun `times beat interval`() {
        val schedule = EnvoySchedule(listOf("12:00"), 20)
        assertFalse(schedule.isDueAt(now = LocalTime.of(13, 0), lastStart = null, ticksSinceLastStart = 999_999))
    }

    @Test
    fun `interval fires at tick count`() {
        val schedule = EnvoySchedule(emptyList(), 1200)
        assertFalse(schedule.isDueAt(now = LocalTime.of(9, 0), lastStart = null, ticksSinceLastStart = 1199))
        assertTrue(schedule.isDueAt(now = LocalTime.of(9, 0), lastStart = null, ticksSinceLastStart = 1200))
        assertTrue(schedule.isDueAt(now = LocalTime.of(9, 0), lastStart = null, ticksSinceLastStart = 5000))
    }

    @Test
    fun `no schedule has no next start`() {
        assertNull(EnvoySchedule(emptyList(), 0).ticksUntilNext(LocalTime.of(9, 0), 0))
    }

    @Test
    fun `interval counts down to zero`() {
        val schedule = EnvoySchedule(emptyList(), 1200)
        assertEquals(expected = 400, actual = schedule.ticksUntilNext(LocalTime.of(9, 0), 800))
        assertEquals(expected = 0, actual = schedule.ticksUntilNext(LocalTime.of(9, 0), 1200))
        assertEquals(expected = 0, actual = schedule.ticksUntilNext(LocalTime.of(9, 0), 9999))
    }

    /**
     * 11:00 -> one hour to 12:00 -> 3600s -> 72000 ticks
     */
    @Test
    fun `time picks soonest slot today`() {
        val schedule = EnvoySchedule(listOf("12:00", "18:30"), 0)
        assertEquals(expected = 72_000, actual = schedule.ticksUntilNext(LocalTime.of(11, 0), 0))
    }

    /**
     * 13:00 -> 23 hours to tomorrow's 12:00 -> 82800s -> 1656000 ticks
     */
    @Test
    fun `time wraps to tomorrow`() {
        val schedule = EnvoySchedule(listOf("12:00"), 0)
        assertEquals(expected = 1_656_000, actual = schedule.ticksUntilNext(LocalTime.of(13, 0), 0))
    }
}
