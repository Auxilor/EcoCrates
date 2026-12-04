package com.willfp.ecocrates.api.envoy

/** An envoy from the `envoys/` folder. */
interface EnvoyCategory {
    val id: String

    /** The formatted name. */
    val name: String

    /** How long the envoy runs, in ticks. */
    val duration: Int

    /** The crate rarities, in config order. */
    val rarities: List<EnvoyRarity>

    val spawns: EnvoySpawnSettings

    /** If the envoy has an enabled start flare. */
    val hasFlare: Boolean

    /** If the envoy has an enabled compass. */
    val hasCompass: Boolean
}
