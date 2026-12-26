package wiki.ecohub.ecocrates.rewards.service

/**
 * The kinds of reward source.
 *
 * @property id The ID used in pending-reward storage and permissions.
 */
enum class SourceType(val id: String) {
    CRATE("crate"),
    POUCH("pouch")
}
