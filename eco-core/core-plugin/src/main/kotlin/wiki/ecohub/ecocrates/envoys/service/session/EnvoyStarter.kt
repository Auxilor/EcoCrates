package wiki.ecohub.ecocrates.envoys.service.session

import org.bukkit.Bukkit
import org.bukkit.Location
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyRarity
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Plans and places the crates of a new session.
 *
 * `placeEach`: Places each planned spawn on the region that owns it, then runs `complete` on the
 * global region once every placement has finished, or straight away if there are none.
 *
 * @param plugin Schedules placements on the region that owns each spawn.
 * @param spawner Finds and fills the spawn locations.
 * @param isActive If a session is running.
 * @param activate Makes a placed session the running one. Returns false if it has no crates.
 */
class EnvoyStarter(
    private val plugin: EcoPlugin,
    private val spawner: EnvoySpawner,
    private val isActive: () -> Boolean,
    private val activate: (EnvoySession) -> Boolean
) {
    private val starting = AtomicBoolean(false)

    /** Starts a session, as [EnvoySessions.start] describes. */
    fun start(category: EnvoyCategory, onResult: (Boolean) -> Unit): Boolean {
        if (Prerequisite.HAS_FOLIA.isMet) {
            return startRegionized(category, onResult)
        }

        val started = startNow(category)
        onResult(started)
        return started
    }

    /** Forgets a start still being placed. */
    fun reset() {
        starting.set(false)
    }

    private fun startNow(category: EnvoyCategory): Boolean {
        if (isActive()) {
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
        if (isActive() || !starting.compareAndSet(false, true)) {
            onResult(false)
            return false
        }

        Bukkit.getServer().runGlobal(plugin) {
            val session = EnvoySession(category, category.duration)
            val planned = spawner.candidates(category).mapNotNull { candidate ->
                category.randomRarity()?.let { it to candidate }
            }

            placeEach(session, planned) {
                val started = !isActive() && activate(session)

                if (!started) {
                    session.despawnAll()
                }

                starting.set(false)
                onResult(started)
            }
        }

        return true
    }

    private fun placeEach(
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
                placeThen(session, rarity to candidate) {
                    if (pending.decrementAndGet() == 0) {
                        plugin.scheduler.global().run { complete() }
                    }
                }
            }
        }
    }

    private fun placeThen(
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
}
