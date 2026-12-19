package wiki.ecohub.ecocrates.envoys.service.session

import wiki.ecohub.ecocrates.envoys.model.SpawnLocationMode
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyPlacement
import wiki.ecohub.ecocrates.envoys.service.EnvoyRarity
import org.bukkit.Bukkit
import org.bukkit.Location
import wiki.ecohub.core.plugin.EcoPlugin

/** Rolls where an envoy's crates go and places them into a session. */
class EnvoySpawner(
    private val plugin: EcoPlugin,
    private val placement: EnvoyPlacement
) {
    private val points
        get() = placement.points

    private val locator
        get() = placement.locator

    fun placeSpawn(session: EnvoySession, rarity: EnvoyRarity, candidate: Location) {
        val category = session.category
        val resolved = locator.resolve(candidate)

        if (resolved == null) {
            plugin.logger.warning(
                "Envoy '${category.id}' rarity '${rarity.id}': no air block found near " +
                    "${candidate.world?.name.orEmpty()}@${candidate.blockX},${candidate.blockY}," +
                    "${candidate.blockZ} - skipping this crate."
            )
            return
        }

        val spawn = SpawnedEnvoy(category, rarity, resolved, plugin)
        spawn.place(withFireworks = true)
        session.addSpawn(spawn)
    }

    /**
     * Candidate locations for one session. Points mode uses each point at most
     * once, so a session spawns no more crates than the category has points.
     */
    fun candidates(category: EnvoyCategory): List<Location> {
        val count = category.rollSpawnCount()

        val candidates = when (category.locationMode) {
            SpawnLocationMode.POINTS -> points.get(category.id).values.shuffled().take(count)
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
        val box = category.radiusBox
        val world = box?.let { radius -> Bukkit.getWorlds().firstOrNull { it.name.equals(radius.worldName, true) } }

        return if (box == null || world == null) {
            emptyList()
        } else {
            List(count) {
                box.roll().let { pos -> Location(world, pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble()) }
            }
        }
    }
}
