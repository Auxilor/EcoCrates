package wiki.ecohub.ecocrates.api.envoy

/** The items an envoy can have. */
enum class EnvoyItemType(
    /** The name used in commands. */
    val token: String
) {
    /** The flare that starts the envoy. */
    FLARE("flare"),
    /** The compass that points to the nearest crate. */
    COMPASS("compass")
}
