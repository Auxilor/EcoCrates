package wiki.ecohub.ecocrates.envoys.service.session

import org.bukkit.Bukkit
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.world.isInLoadedChunk
import wiki.ecohub.game.world.runOwned

/**
 * The one place that knows whether an envoy is running.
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
    spawner: EnvoySpawner,
    private val onClose: () -> Unit
) {
    @Volatile
    var active: EnvoySession? = null
        private set

    /** When each category last started. */
    val timers = EnvoyTimers()

    private val starter = EnvoyStarter(plugin, spawner, { active != null }, ::activate)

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
    fun start(category: EnvoyCategory, onResult: (Boolean) -> Unit = {}): Boolean =
        starter.start(category, onResult)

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
        timers.markStarted(category.id)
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
            ?: plugin.langYml.getFormattedString("messages.envoy-no-top-collector")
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
        timers.advance()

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
        timers.markStarted(session.category.id)
        store.save(session)
    }

    /**
     * Tears down visuals and world blocks on disable, but leaves the file
     * intact so [restore] can bring the session back.
     */
    fun shutdown() {
        starter.reset()

        val session = active ?: return

        onClose()
        store.save(session)
        session.despawnAll()
        active = null
    }

}
