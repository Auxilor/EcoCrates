package wiki.ecohub.ecocrates.envoys.model

/**
 * Envoy crates float down from [height] blocks above their spawn point at
 * [speed] blocks per tick, and become claimable once they land.
 */
class EnvoyFall(
    val height: Double,
    val speed: Double
)
