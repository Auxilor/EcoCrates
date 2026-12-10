package com.willfp.ecocrates.pouches.service

import com.willfp.ecocrates.crates.service.CrateOpenState
import com.willfp.ecocrates.rewards.service.PendingRewards
import com.willfp.ecocrates.rewards.service.RewardResolver

/** What every pouch shares: the open state it opens through, offline queueing and lang messages. */
class PouchServices(
    val state: CrateOpenState,
    val pendingRewards: PendingRewards,
    val resolver: RewardResolver,
    val lang: (String) -> String
)
