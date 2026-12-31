package wiki.ecohub.ecocrates.api.envoy

/** An envoy from the `envoys/` folder. */
interface EnvoyCategory {
    /** The id, from the file name. */
    val id: String

    /** The formatted name. */
    val name: String

    /** How long the envoy runs, in ticks. */
    val duration: Int

    /** The crate rarities, in config order. */
    val rarities: List<EnvoyRarity>

    /** Where and how many crates spawn, and when the envoy starts. */
    val spawns: EnvoySpawnSettings

    /** If the envoy has an enabled start flare. */
    val hasFlare: Boolean

    /** If the envoy has an enabled compass. */
    val hasCompass: Boolean
}
