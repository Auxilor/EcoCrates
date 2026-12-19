package wiki.ecohub.ecocrates.api.crate

/** A crate's open, payment, reroll and placed-crate settings. */
data class CrateSettings(
    /** The open and reroll permissions. */
    val permissions: CratePermissions,
    /** The pay-to-open settings. */
    val payToOpen: PayToOpenSettings,
    /** The reroll settings. */
    val rerolls: RerollSettings,
    /** The placed-crate settings. */
    val placed: PlacedSettings
)

/** The permission nodes for opening and rerolling a crate. */
data class CratePermissions(
    /** The permission node for opening. */
    val open: String,
    /** The permission node for rerolling. */
    val reroll: String
)

/** Opening a crate for money: [price] is charged in [currency] when [isEnabled]. */
data class PayToOpenSettings(
    /** If opening for money is enabled. */
    val isEnabled: Boolean,
    /** The price of one open. */
    val price: Double,
    /** The currency the price is charged in. */
    val currency: String
)

/** How many times a crate's rewards can be rerolled; [maxRerolls] counts only when [isEnabled]. */
data class RerollSettings(
    /** If rerolls are enabled. */
    val isEnabled: Boolean,
    /** The most rerolls per open. */
    val maxRerolls: Int
)

/** How a placed crate behaves and looks. */
data class PlacedSettings(
    /** If shift-right-clicking opens every key at once. */
    val isShiftRightClickOpenAllEnabled: Boolean,
    /** If open effects run once per key when opening all. */
    val isOpenAllEffectsPerKey: Boolean,
    /** If the placed crate shows a random reward above it. */
    val isShowingRandomReward: Boolean
)
