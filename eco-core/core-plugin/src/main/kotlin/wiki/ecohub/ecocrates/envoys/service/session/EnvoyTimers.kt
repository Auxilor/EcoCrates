package wiki.ecohub.ecocrates.envoys.service.session

import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import java.time.LocalTime
import java.util.concurrent.ConcurrentHashMap

/** Remembers when each category last started, for the auto-start scheduler. */
class EnvoyTimers {
    private val lastStartTick = ConcurrentHashMap<String, Long>()

    private val startTimes = ConcurrentHashMap<String, LocalTime>()

    fun lastStartTime(categoryId: String): LocalTime? = startTimes[categoryId]

    @Volatile
    private var currentTick = 0L

    /** Records a start of [categoryId] now. */
    fun markStarted(categoryId: String) {
        lastStartTick[categoryId] = currentTick
        startTimes[categoryId] = LocalTime.now()
    }

    /**
     * Undoes the scheduler bookkeeping from a start, so that a flare with
     * reset-schedule: false leaves the category's own timer running.
     */
    fun clearStartMark(categoryId: String) {
        lastStartTick.remove(categoryId)
        startTimes.remove(categoryId)
    }

    fun lastStartTicks(categoryId: String): Long =
        currentTick - (lastStartTick[categoryId] ?: 0L)

    /**
     * Ticks until this category next auto-starts, or null if it has no
     * schedule. Returns 0 while a session is already running, since the
     * schedule is skipped rather than queued.
     */
    fun ticksUntilStart(category: EnvoyCategory): Int? =
        category.schedule.takeIf { it.isEnabled }?.ticksUntilNext(LocalTime.now(), lastStartTicks(category.id))

    /** Counts one tick. */
    fun advance() {
        currentTick++
    }
}
