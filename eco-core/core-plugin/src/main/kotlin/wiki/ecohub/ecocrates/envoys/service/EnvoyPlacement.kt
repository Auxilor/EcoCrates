package wiki.ecohub.ecocrates.envoys.service

/** Where an envoy's crates can go: the saved points and the search for a free block near a candidate. */
class EnvoyPlacement(
    val points: EnvoyPoints,
    val locator: SpawnLocator
)
