package com.willfp.ecocrates.envoy.session

import com.willfp.ecocrates.envoy.EnvoyCategory
import com.willfp.ecocrates.envoy.EnvoyRarity
import com.willfp.ecocrates.envoy.compass.EnvoyCompasses
import com.willfp.ecocrates.envoy.spawn.EnvoyPoints
import com.willfp.ecocrates.envoy.spawn.SpawnLocationMode
import com.willfp.ecocrates.envoy.spawn.SpawnLocator
import com.willfp.ecocrates.plugin
import org.bukkit.Bukkit
import org.bukkit.Location
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.world.isInLoadedChunk
import wiki.ecohub.game.world.runOwned
import java.time.LocalTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * The one place that knows whether an envoy is running.
 *
 * Only one session may be active globally. Starting one while another runs
 * fails - an admin or a schedule stepping on a live player-facing event
 * should be visible, not a silent takeover.
 */
object EnvoySessions {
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
    fun remaining(): Int = active?.spawns?.size ?: 0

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

        for (candidate in rollCandidates(category)) {
            val rarity = category.randomRarity() ?: continue

            placeSpawn(session, rarity, candidate)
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
            val planned = mutableListOf<Pair<EnvoyRarity, Location>>()

            for (candidate in rollCandidates(category)) {
                val rarity = category.randomRarity() ?: continue

                planned.add(rarity to candidate)
            }

            val complete = {
                val started = active == null && activate(session)

                if (!started) {
                    session.despawnAll()
                }

                starting.set(false)
                onResult(started)
            }

            if (planned.isEmpty()) {
                complete()
                return@runGlobal
            }

            val pending = AtomicInteger(planned.size)

            for ((rarity, candidate) in planned) {
                plugin.scheduler.at(candidate).run {
                    try {
                        placeSpawn(session, rarity, candidate)
                    } finally {
                        if (pending.decrementAndGet() == 0) {
                            plugin.scheduler.global().run { complete() }
                        }
                    }
                }
            }
        }

        return true
    }

    private fun placeSpawn(session: EnvoySession, rarity: EnvoyRarity, candidate: Location) {
        val category = session.category
        val resolved = SpawnLocator.resolve(candidate)

        if (resolved == null) {
            plugin.logger.warning(
                "Envoy '${category.id}' rarity '${rarity.id}': no air block found near " +
                    "${candidate.world?.name}@${candidate.blockX},${candidate.blockY}," +
                    "${candidate.blockZ} - skipping this crate."
            )
            return
        }

        val spawn = SpawnedEnvoy(category, rarity, resolved)
        spawn.place(withFireworks = true)
        session.addSpawn(spawn)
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
        EnvoySessionStore.save(session)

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

        EnvoyCompasses.deactivateAll()
        EnvoyBossBarManager.clear()

        // Snapshot before despawnAll clears the spawn list.
        val remaining = session.spawns.size
        val collected = session.collectedCount
        val topCollector = session.topCollector?.let { PlayerUtils.getSavedDisplayName(it) }
            ?: plugin.langYml.getMessage("envoy-no-top-collector")
        val topAmount = session.topCollectorAmount

        active = null
        session.despawnAll()
        EnvoySessionStore.clear()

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
        val session = active ?: return false

        session.removeSpawn(spawn)
        spawn.despawn()

        if (session.spawns.isEmpty()) {
            return true
        }

        EnvoySessionStore.save(session)
        return false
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
        if (!plugin.configYml.getBool("envoy.restore-session-on-restart")) {
            EnvoySessionStore.clear()
            return
        }

        val session = EnvoySessionStore.load() ?: return

        if (session.spawns.isEmpty() || session.ticksRemaining <= 0) {
            session.despawnAll()
            EnvoySessionStore.clear()
            return
        }

        for (spawn in session.spawns) {
            spawn.blockLocation.runOwned(plugin) { spawn.place(withFireworks = false) }
        }

        active = session
        markStarted(session.category.id)
        EnvoySessionStore.save(session)
    }

    /**
     * Tears down visuals and world blocks on disable, but leaves the file
     * intact so [restore] can bring the session back.
     */
    fun shutdown() {
        starting.set(false)

        val session = active ?: return

        EnvoyCompasses.deactivateAll()
        EnvoyBossBarManager.clear()
        EnvoySessionStore.save(session)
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
    fun ticksUntilStart(category: EnvoyCategory): Int? {
        if (!category.schedule.isEnabled) {
            return null
        }

        return category.schedule.ticksUntilNext(
            LocalTime.now(),
            lastStartTicks(category.id)
        )
    }

    /**
     * Candidate locations for one session. Points mode uses each point at most
     * once, so a session spawns no more crates than the category has points.
     */
    private fun rollCandidates(category: EnvoyCategory): List<Location> {
        val count = category.rollSpawnCount()

        val candidates = when (category.locationMode) {
            SpawnLocationMode.POINTS -> EnvoyPoints.get(category.id).values.shuffled().take(count)
            SpawnLocationMode.RADIUS -> rollRadiusCandidates(category, count)
        }

        if (count > 0 && candidates.isEmpty()) {
            plugin.logger.warning(
                "Envoy '${category.id}' could not roll a candidate location - " +
                    "check its location-type configuration."
            )
        }

        return candidates
    }

    private fun rollRadiusCandidates(category: EnvoyCategory, count: Int): List<Location> {
        val box = category.radiusBox ?: return emptyList()
        val world = Bukkit.getWorlds()
            .firstOrNull { it.name.equals(box.worldName, true) } ?: return emptyList()

        return List(count) {
            box.roll().let { Location(world, it.x.toDouble(), it.y.toDouble(), it.z.toDouble()) }
        }
    }
}
