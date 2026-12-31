package wiki.ecohub.ecocrates.envoys.model

import java.time.LocalTime

/**
 * When a category should automatically start a session.
 *
 * If [startTimes] is non-empty it takes priority and [intervalTicks] is ignored,
 * matching the design: a category schedules on wall-clock times OR on an
 * interval, never both.
 */
class EnvoySchedule(
    val startTimes: List<String>,
    val intervalTicks: Int
) {
    private val times: List<LocalTime> = startTimes.mapNotNull { parseTime(it) }

    val isEnabled: Boolean
        get() = this.times.isNotEmpty() || intervalTicks > 0

    /**
     * Whether a session should start right now.
     *
     * [now] is the current wall-clock time, [lastStart] the wall-clock time of
     * this category's last automatic start (null if it has never started), and
     * [ticksSinceLastStart] how many ticks have elapsed since then.
     *
     * Guard against firing repeatedly for every check inside the same minute.
     */
    fun isDueAt(now: LocalTime, lastStart: LocalTime?, ticksSinceLastStart: Long): Boolean {
        val matches = times.any { it.hour == now.hour && it.minute == now.minute }
        val alreadyStartedThisMinute = lastStart != null &&
            lastStart.hour == now.hour &&
            lastStart.minute == now.minute

        return when {
            times.isNotEmpty() -> matches && !alreadyStartedThisMinute
            intervalTicks > 0 -> ticksSinceLastStart >= intervalTicks
            else -> false
        }
    }

    /**
     * Ticks until the next scheduled start. Times take priority over the
     * interval, matching [isDueAt].
     *
     * Wrap to tomorrow if today's slot has already passed.
     */
    fun ticksUntilNext(now: LocalTime, ticksSinceLastStart: Long): Int? {
        val secondsNow = now.toSecondOfDay()

        return when {
            times.isNotEmpty() -> {
                val secondsUntil = times
                    .map { it.toSecondOfDay() }
                    .minOf { target ->
                        if (target >= secondsNow) target - secondsNow else target - secondsNow + SECONDS_PER_DAY
                    }

                secondsUntil * TICKS_PER_SECOND
            }

            intervalTicks > 0 -> {
                (intervalTicks - ticksSinceLastStart).coerceAtLeast(0).toInt()
            }

            else -> {
                null
            }
        }
    }
}

private const val SECONDS_PER_DAY = 86_400
private const val TICKS_PER_SECOND = 20
private const val TIME_PARTS = 2
private val HOURS = 0..23
private val MINUTES = 0..59

private fun parseTime(raw: String): LocalTime? {
    val split = raw.trim().split(":")
    val hour = split.firstOrNull()?.toIntOrNull()?.takeIf { split.size == TIME_PARTS && it in HOURS }
    val minute = split.getOrNull(1)?.toIntOrNull()?.takeIf { it in MINUTES }

    return if (hour != null && minute != null) LocalTime.of(hour, minute) else null
}
