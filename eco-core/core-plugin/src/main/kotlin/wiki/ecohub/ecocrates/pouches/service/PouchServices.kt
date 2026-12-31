package wiki.ecohub.ecocrates.pouches.service

import wiki.ecohub.ecocrates.crates.service.CrateOpenState
import wiki.ecohub.ecocrates.rewards.service.PendingRewards
import wiki.ecohub.ecocrates.rewards.service.RewardResolver

/** What every pouch shares: the open state it opens through, offline queueing and lang messages. */
class PouchServices(
    val state: CrateOpenState,
    val pendingRewards: PendingRewards,
    val resolver: RewardResolver,
    val lang: (String) -> String
)
