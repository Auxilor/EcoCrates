package wiki.ecohub.ecocrates.envoys.service

import org.bukkit.Location
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.world.isReachable
import kotlin.math.abs

class SpawnLocator(private val plugin: EcoPlugin) {
    /**
     * Find a legal spawn block at or near [candidate].
     *
     * A legal spot is an air block with a solid, non-liquid block directly
     * beneath it, so crates land on the ground instead of floating or sinking.
     * Returns null if nothing legal is found within the configured scan radius.
     *
     * Must run on the region owning [candidate]. Blocks owned by another region
     * are skipped, so on Folia the scan stops at region borders.
     *
     * Expand outwards a shell at a time so the nearest legal spot wins.
     */
    fun resolve(candidate: Location): Location? {
        val world = candidate.world
        val scanRadius = plugin.configYml.getInt("envoy.spawn-scan-radius").coerceAtLeast(0)
        val above = world?.let { candidate.block.getRelative(0, 1, 0).location }

        return when {
            world == null || above == null -> null
            isLegal(candidate) -> candidate.block.location
            isLegal(above) -> above
            else -> (1..scanRadius).asSequence()
                .flatMap { radius -> shellOffsets(radius) }
                .map { (x, y, z) ->
                    Location(
                        world,
                        (candidate.blockX + x).toDouble(),
                        (candidate.blockY + y).toDouble(),
                        (candidate.blockZ + z).toDouble()
                    )
                }
                .firstOrNull { it.isReachable() && isLegal(it) }
                ?.run { block.location }
        }
    }

    private fun isLegal(location: Location): Boolean {
        val world = location.world
        val inHeight = world != null && location.blockY > world.minHeight && location.blockY < world.maxHeight
        val block = if (inHeight) location.block.takeIf { it.type.isAir } else null
        val below = block?.getRelative(0, -1, 0)

        return below != null && below.type.isSolid && !below.isLiquid
    }

    companion object {
        /**
         * Offsets on the surface of a cube shell of the given [radius], i.e. every
         * point where the largest coordinate magnitude equals [radius], nearest
         * first. Generated directly instead of filtered out of the full cube, so
         * cost stays O(radius^2) per shell instead of O(radius^3).
         *
         * Any z is on the shell as long as x or y is already at the radius. When x and y
         * are both inside the shell, only the two z caps qualify.
         */
        internal fun shellOffsets(radius: Int): List<Triple<Int, Int, Int>> = sequence {
            for (x in -radius..radius) {
                for (y in -radius..radius) {
                    for (z in shellZs(x, y, radius)) {
                        yield(Triple(first = x, second = y, third = z))
                    }
                }
            }
        }.sortedBy { (x, y, z) -> x * x + y * y + z * z }.toList()

        private fun shellZs(x: Int, y: Int, radius: Int): List<Int> =
            if (abs(x) == radius || abs(y) == radius) (-radius..radius).toList() else listOf(-radius, radius)
    }
}
