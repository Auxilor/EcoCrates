package wiki.ecohub.ecocrates.crates.service.open

import wiki.ecohub.ecocrates.crates.service.roll.RollSession
import wiki.ecohub.ecocrates.rewards.service.PendingRewards
import wiki.ecohub.core.plugin.EcoPlugin

/** What every [OpenSession] shares. */
class OpenServices(
    val plugin: EcoPlugin,
    val sessions: OpenSessions,
    val rollSession: RollSession,
    val rerollOffers: RerollOffers,
    val pendingRewards: PendingRewards
)
