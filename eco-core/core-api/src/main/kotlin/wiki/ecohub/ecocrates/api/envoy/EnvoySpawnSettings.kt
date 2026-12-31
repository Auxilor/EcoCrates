package wiki.ecohub.ecocrates.api.envoy

/**
 * Where and how many crates an envoy spawns. [startTimes] are `HH:mm` times of day and
 * [intervalTicks] repeats the envoy; both empty or 0 means it only starts by command, flare or effect.
 */
data class EnvoySpawnSettings(
    /** How crate locations are picked. */
    val locationType: EnvoyLocationType,
    /** The fewest crates to spawn. */
    val minSpawns: Int,
    /** The most crates to spawn. */
    val maxSpawns: Int,
    /** The `HH:mm` times of day the envoy starts. */
    val startTimes: List<String>,
    /** Ticks between scheduled starts, or 0 for none. */
    val intervalTicks: Int
)

/** Where an envoy's crates spawn: around a centre, or at saved points. */
enum class EnvoyLocationType {
    /** Crates spawn at random spots within a radius of a centre. */
    RADIUS,
    /** Crates spawn at the saved spawn points. */
    POINTS
}
