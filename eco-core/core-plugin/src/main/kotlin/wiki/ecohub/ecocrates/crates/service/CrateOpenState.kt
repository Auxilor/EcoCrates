package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.crates.service.open.OpenServices
import wiki.ecohub.ecocrates.crates.service.open.OpenSessions
import wiki.ecohub.ecocrates.crates.service.open.OpeningPlayers
import wiki.ecohub.ecocrates.crates.service.roll.RollEnvironment

/** The open state a crate open checks and starts sessions in. */
class CrateOpenState(
    val openingPlayers: OpeningPlayers,
    val sessions: OpenSessions,
    val openServices: OpenServices,
    val rollEnvironment: RollEnvironment
)
