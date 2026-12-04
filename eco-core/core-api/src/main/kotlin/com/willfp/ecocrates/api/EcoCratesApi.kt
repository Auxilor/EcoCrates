package com.willfp.ecocrates.api

import com.willfp.ecocrates.api.crate.CratesManager
import com.willfp.ecocrates.api.envoy.EnvoysManager
import com.willfp.ecocrates.api.key.KeysManager
import com.willfp.ecocrates.api.placed.PlacedCratesManager
import com.willfp.ecocrates.api.pouch.PouchesManager
import com.willfp.ecocrates.api.reward.RewardsManager
import org.bukkit.Bukkit

/** The EcoCrates API, registered with the Bukkit services manager while EcoCrates is enabled. */
interface EcoCratesApi {
    val crates: CratesManager

    val keys: KeysManager

    val rewards: RewardsManager

    val pouches: PouchesManager

    val envoys: EnvoysManager

    val placedCrates: PlacedCratesManager

    companion object {
        @JvmStatic
        fun get(): EcoCratesApi =
            Bukkit.getServicesManager().load(EcoCratesApi::class.java) ?: error("EcoCrates is not enabled")
    }
}
