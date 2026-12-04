package com.willfp.ecocrates.crates.service

import com.willfp.ecocrates.crates.service.open.OpenServices
import com.willfp.ecocrates.crates.service.open.OpenSessions
import com.willfp.ecocrates.crates.service.open.OpeningPlayers
import com.willfp.ecocrates.crates.service.roll.RollEnvironment

/** The open state a crate open checks and starts sessions in. */
class CrateOpenState(
    val openingPlayers: OpeningPlayers,
    val sessions: OpenSessions,
    val openServices: OpenServices,
    val rollEnvironment: RollEnvironment
)
