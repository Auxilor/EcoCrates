package wiki.ecohub.ecocrates.core.location

import org.bukkit.Bukkit
import org.bukkit.Location

private const val COORDINATE_COUNT = 3

/** Serialised as `worldname@x,y,z`, for storage that needs a flat single-string form. */
internal fun Location.toShortString(): String =
    "${world!!.name.lowercase()}@$blockX,$blockY,$blockZ"

/** Reads a location written by [toShortString], or null if it is malformed or its world isn't loaded. */
internal fun locationFromShortString(string: String): Location? {
    val split = string.split("@")
    val coords = if (split.size == 2) split[1].split(",") else emptyList()
    val xyz = coords.mapNotNull { it.toIntOrNull() }
        .takeIf { coords.size == COORDINATE_COUNT && it.size == COORDINATE_COUNT }
    val world = xyz?.let { Bukkit.getWorlds().firstOrNull { world -> world.name.equals(split[0], true) } }

    return if (world != null && xyz != null) {
        Location(world, xyz[0].toDouble(), xyz[1].toDouble(), xyz[2].toDouble())
    } else {
        null
    }
}
