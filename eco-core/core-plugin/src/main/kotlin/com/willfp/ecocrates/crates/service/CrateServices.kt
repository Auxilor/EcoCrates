package com.willfp.ecocrates.crates.service

import com.willfp.ecocrates.rewards.service.Reward

/** What every crate shares. */
class CrateServices(
    val opener: CrateOpener,
    val placedOpener: PlacedCrateOpener,
    val rewarding: CrateRewarding,
    val findReward: (String) -> Reward?,
    val lang: (String) -> String
)
