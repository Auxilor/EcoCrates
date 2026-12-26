package wiki.ecohub.ecocrates.core.api

import wiki.ecohub.ecocrates.api.EcoCratesApi
import wiki.ecohub.ecocrates.api.crate.CratesManager
import wiki.ecohub.ecocrates.api.envoy.EnvoysManager
import wiki.ecohub.ecocrates.api.key.KeysManager
import wiki.ecohub.ecocrates.api.placed.PlacedCratesManager
import wiki.ecohub.ecocrates.api.pouch.PouchesManager
import wiki.ecohub.ecocrates.api.reward.RewardsManager

/** The API, as registered with the services manager. */
class EcoCratesServices(
    override val crates: CratesManager,
    override val keys: KeysManager,
    override val rewards: RewardsManager,
    override val pouches: PouchesManager,
    override val envoys: EnvoysManager,
    override val placedCrates: PlacedCratesManager
) : EcoCratesApi
