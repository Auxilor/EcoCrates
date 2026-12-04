package com.willfp.ecocrates.core.api

import com.willfp.ecocrates.api.EcoCratesApi
import com.willfp.ecocrates.api.crate.CratesManager
import com.willfp.ecocrates.api.envoy.EnvoysManager
import com.willfp.ecocrates.api.key.KeysManager
import com.willfp.ecocrates.api.placed.PlacedCratesManager
import com.willfp.ecocrates.api.pouch.PouchesManager
import com.willfp.ecocrates.api.reward.RewardsManager

/** The API, as registered with the services manager. */
class EcoCratesServices(
    override val crates: CratesManager,
    override val keys: KeysManager,
    override val rewards: RewardsManager,
    override val pouches: PouchesManager,
    override val envoys: EnvoysManager,
    override val placedCrates: PlacedCratesManager
) : EcoCratesApi
