package com.willfp.ecocrates.api.envoy

/**
 * Where and how many crates an envoy spawns. [startTimes] are `HH:mm` times of day and
 * [intervalTicks] repeats the envoy; both empty or 0 means it only starts by command, flare or effect.
 */
data class EnvoySpawnSettings(
    val locationType: EnvoyLocationType,
    val minSpawns: Int,
    val maxSpawns: Int,
    val startTimes: List<String>,
    val intervalTicks: Int
)

/** Where an envoy's crates spawn: around a centre, or at saved points. */
enum class EnvoyLocationType {
    RADIUS,
    POINTS
}
