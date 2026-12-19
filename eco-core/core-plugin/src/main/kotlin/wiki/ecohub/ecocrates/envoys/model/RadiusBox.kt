package wiki.ecohub.ecocrates.envoys.model

import kotlin.random.Random

/** A whole-number block coordinate. */
data class BlockPos(
    val x: Int,
    val y: Int,
    val z: Int
)

/**
 * A box in a single world that spawn candidates are rolled inside of.
 */
class RadiusBox(
    val worldName: String,
    val center: BlockPos,
    xRadius: Int,
    yRadius: Int,
    zRadius: Int
) {
    val xRadius = xRadius.coerceAtLeast(0)
    val yRadius = yRadius.coerceAtLeast(0)
    val zRadius = zRadius.coerceAtLeast(0)

    /** Picks a uniformly random position within this box. */
    fun roll(random: Random = Random.Default) = BlockPos(
        x = center.x + random.nextInt(from = -xRadius, until = xRadius + 1),
        y = center.y + random.nextInt(from = -yRadius, until = yRadius + 1),
        z = center.z + random.nextInt(from = -zRadius, until = zRadius + 1)
    )
}
