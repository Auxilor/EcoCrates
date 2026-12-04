package com.willfp.ecocrates.api.crate

/** A crate's open, payment, reroll and placed-crate settings. */
data class CrateSettings(
    val permissions: CratePermissions,
    val payToOpen: PayToOpenSettings,
    val rerolls: RerollSettings,
    val placed: PlacedSettings
)

/** The permission nodes for opening and rerolling a crate. */
data class CratePermissions(
    val open: String,
    val reroll: String
)

/** Opening a crate for money: [price] is charged in [currency] when [isEnabled]. */
data class PayToOpenSettings(
    val isEnabled: Boolean,
    val price: Double,
    val currency: String
)

/** How many times a crate's rewards can be rerolled; [maxRerolls] counts only when [isEnabled]. */
data class RerollSettings(
    val isEnabled: Boolean,
    val maxRerolls: Int
)

/** How a placed crate behaves and looks. */
data class PlacedSettings(
    val isShiftRightClickOpenAllEnabled: Boolean,
    val isOpenAllEffectsPerKey: Boolean,
    val isShowingRandomReward: Boolean
)
