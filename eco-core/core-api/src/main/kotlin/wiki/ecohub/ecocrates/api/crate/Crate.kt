package wiki.ecohub.ecocrates.api.crate

/** A crate from the `crates/` folder. */
interface Crate {
    /** The id, from the file name. */
    val id: String

    /** The formatted name. */
    val name: String

    /** The id of the key in `keys/` that opens this crate. */
    val keyId: String

    /** The ids of the rewards this crate can give, in config order, leaving out unknown ones. */
    val rewardIds: List<String>

    /** The id of the roll animation. */
    val rollId: String

    /** The bonus chance expressions, as percentages, beyond the guaranteed first reward. */
    val bonusChanceExpressions: List<String>

    /** The open, payment, reroll and placed-crate settings. */
    val settings: CrateSettings
}
