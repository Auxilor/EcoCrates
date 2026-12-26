package wiki.ecohub.ecocrates.api.envoy

/** One rarity of an envoy's crates. */
interface EnvoyRarity {
    /** The rarity id, unique within its envoy. */
    val id: String

    /** The id of the envoy it belongs to. */
    val categoryId: String

    /** The formatted name. */
    val displayName: String

    /** How likely a crate is this rarity, against the other rarities' weights. */
    val weight: Double

    /** Ticks before the same player can collect this rarity again. */
    val collectionCooldown: Int

    /** The ids of the rewards a crate of this rarity can give, leaving out unknown ones. */
    val rewardIds: List<String>
}
