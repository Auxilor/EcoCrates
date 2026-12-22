package wiki.ecohub.ecocrates.envoys.service.session

import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyRarity
import org.bukkit.Bukkit
import org.bukkit.Location
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.world.isInLoadedChunk
import wiki.ecohub.game.world.runOwned
import java.time.LocalTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

private fun placeEach(
    plugin: EcoPlugin,
    spawner: EnvoySpawner,
    session: EnvoySession,
    planned: List<Pair<EnvoyRarity, Location>>,
    complete: () -> Unit
) {
    val pending = AtomicInteger(planned.size)

    if (planned.isEmpty()) {
        complete()
    }

    for ((rarity, candidate) in planned) {
        plugin.scheduler.atLocation(candidate).run {
            placeThen(spawner, session, rarity to candidate) {
                if (pending.decrementAndGet() == 0) {
                    plugin.scheduler.global().run { complete() }
                }
            }
        }
    }
}

private fun placeThen(
    spawner: EnvoySpawner,
    session: EnvoySession,
    spawn: Pair<EnvoyRarity, Location>,
    after: () -> Unit
) {
    try {
        spawner.placeSpawn(session, spawn.first, spawn.second)
    } finally {
        after()
    }
}

/**
 * The one place that knows whether an envoy is running.
 *
 * `placeEach`: Places each planned spawn on the region that owns it, then runs `complete` on the
 * global region once every placement has finished, or straight away if there are none.
 *
 * Only one session may be active globally. Starting one while another runs
 * fails - an admin or a schedule stepping on a live player-facing event
 * should be visible, not a silent takeover.
 *
 * In `endNow`: Snapshot before despawnAll clears the spawn list.
 */
class EnvoySessions(
    private val plugin: EcoPlugin,
    private val store: EnvoySessionStore,
    private val spawner: EnvoySpawner,
    private val onClose: () -> Unit
) {
    @Volatile
    var active: EnvoySession? = null
        private set

    // Bookkeeping for the auto-start scheduler, per category.
    private val lastStartTick = ConcurrentHashMap<String, Long>()
    private val lastStartTime = ConcurrentHashMap<String, LocalTime>()

    @Volatile
    private var currentTick = 0L

    private val starting = AtomicBoolean(false)

    fun isActive(categoryId: String? = null): Boolean {
        val session = active ?: return false

        return categoryId == null || session.category.id.equals(categoryId, ignoreCase = true)
    }

    /** Total crates left standing in the active session. */
    fun remaining(): Int = active?.run { spawns.size } ?: 0

    /**
     * Starts a session. Returns false if one is already active, or if the
     * category could not place a single crate.
     *
     * On Folia each crate is placed on the region that owns it, so the session
     * starts later: the return value only says whether the start was accepted,
     * and [onResult] receives the outcome on the global region. Elsewhere both
     * are the outcome, and [onResult] runs before this returns.
     */
    fun start(category: EnvoyCategory, onResult: (Boolean) -> Unit = {}): Boolean {
        if (Prerequisite.HAS_FOLIA.isMet) {
            return startRegionized(category, onResult)
        }

        val started = startNow(category)
        onResult(started)
        return started
    }

    private fun startNow(category: EnvoyCategory): Boolean {
        if (active != null) {
            return false
        }

        val session = EnvoySession(category, category.duration)

        for (candidate in spawner.candidates(category)) {
            val rarity = category.randomRarity() ?: continue

            spawner.placeSpawn(session, rarity, candidate)
        }

        return activate(session)
    }

    private fun startRegionized(category: EnvoyCategory, onResult: (Boolean) -> Unit): Boolean {
        if (active != null || !starting.compareAndSet(false, true)) {
            onResult(false)
            return false
        }

        Bukkit.getServer().runGlobal(plugin) {
            val session = EnvoySession(category, category.duration)
            val planned = spawner.candidates(category).mapNotNull { candidate ->
                category.randomRarity()?.let { it to candidate }
            }

            placeEach(plugin, spawner, session, planned) {
                val started = active == null && activate(session)

                if (!started) {
                    session.despawnAll()
                }

                starting.set(false)
                onResult(started)
            }
        }

        return true
    }

    private fun activate(session: EnvoySession): Boolean {
        val category = session.category

        if (session.spawns.isEmpty()) {
            plugin.logger.warning(
                "Envoy '${category.id}' started but placed no crates - ending it immediately."
            )
            return false
        }

        session.totalSpawned = session.spawns.size

        active = session
        markStarted(category.id)
        store.save(session)

        category.triggerStartEffects(session.totalSpawned)

        return true
    }

    /**
     * Runs on the global region, as it tears down state across every region.
     */
    fun end() {
        Bukkit.getServer().runGlobal(plugin) { endNow() }
    }

    private fun endNow() {
        val session = active ?: return

        onClose()

        val remaining = session.spawns.size
        val collected = session.collectedCount
        val topCollector = session.topCollector?.let { PlayerUtils.getSavedDisplayName(it) }
            ?: plugin.langYml.getMessage("envoy-no-top-collector")
        val topAmount = session.topCollectorAmount

        active = null
        session.despawnAll()
        store.clear()

        session.category.triggerEndEffects(topCollector, topAmount, collected, remaining)
    }

    /**
     * Called when a player collects a crate. Removes and despawns it, but
     * does NOT end the session even if that was the last one - the caller
     * must give the collecting player's own reward and open-effects first,
     * then call [end] itself, so the session's end-effects broadcast never
     * beats the collector's own "you won" message on the final crate.
     *
     * Returns true if this was the last crate and the session is now empty.
     */
    fun collect(spawn: SpawnedEnvoy): Boolean {
        val session = active

        if (session != null) {
            session.removeSpawn(spawn)
            spawn.despawn()
        }

        val isEmpty = session != null && session.spawns.isEmpty()

        if (session != null && !isEmpty) {
            store.save(session)
        }

        return isEmpty
    }

    fun tick(tick: Int) {
        currentTick++

        val session = active ?: return

        for (spawn in session.spawns) {
            if (!spawn.blockLocation.isInLoadedChunk) {
                continue
            }

            spawn.blockLocation.runOwned(plugin) { spawn.tick(tick) }
        }

        session.ticksRemaining--

        if (session.ticksRemaining <= 0) {
            end()
        }
    }

    /** Rebuilds an interrupted session from disk, if configured to. */
    fun restore() {
        val restoreEnabled = plugin.configYml.getBool("envoy.restore-session-on-restart")
        val session = if (restoreEnabled) store.load() else null
        val isLive = session != null && session.spawns.isNotEmpty() && session.ticksRemaining > 0

        if (session != null && isLive) {
            resume(session)
        } else {
            session?.despawnAll()

            if (session != null || !restoreEnabled) {
                store.clear()
            }
        }
    }

    private fun resume(session: EnvoySession) {
        for (spawn in session.spawns) {
            spawn.blockLocation.runOwned(plugin) { spawn.place(withFireworks = false) }
        }

        active = session
        markStarted(session.category.id)
        store.save(session)
    }

    /**
     * Tears down visuals and world blocks on disable, but leaves the file
     * intact so [restore] can bring the session back.
     */
    fun shutdown() {
        starting.set(false)

        val session = active ?: return

        onClose()
        store.save(session)
        session.despawnAll()
        active = null
    }

    fun markStarted(categoryId: String) {
        lastStartTick[categoryId] = currentTick
        lastStartTime[categoryId] = LocalTime.now()
    }

    /**
     * Undoes the scheduler bookkeeping from a start, so that a flare with
     * reset-schedule: false leaves the category's own timer running.
     */
    fun clearStartMark(categoryId: String) {
        lastStartTick.remove(categoryId)
        lastStartTime.remove(categoryId)
    }

    fun lastStartTicks(categoryId: String): Long =
        currentTick - (lastStartTick[categoryId] ?: 0L)

    fun lastStartTime(categoryId: String): LocalTime? = lastStartTime[categoryId]

    /**
     * Ticks until this category next auto-starts, or null if it has no
     * schedule. Returns 0 while a session is already running, since the
     * schedule is skipped rather than queued.
     */
    fun ticksUntilStart(category: EnvoyCategory): Int? =
        category.schedule.takeIf { it.isEnabled }?.ticksUntilNext(LocalTime.now(), lastStartTicks(category.id))
}
