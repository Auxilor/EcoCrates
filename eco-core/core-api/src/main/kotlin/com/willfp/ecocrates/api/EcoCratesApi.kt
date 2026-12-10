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
    /** The loaded crates. */
    val crates: CratesManager

    /** The loaded keys and key balances. */
    val keys: KeysManager

    /** The loaded rewards and win counts. */
    val rewards: RewardsManager

    /** The loaded pouches. */
    val pouches: PouchesManager

    /** The loaded envoys and the running envoy. */
    val envoys: EnvoysManager

    /** The crates placed in the world. */
    val placedCrates: PlacedCratesManager

    /** Access to the registered API. */
    companion object {
        /**
         * Get the registered API.
         *
         * @return The API.
         * @throws IllegalStateException If EcoCrates is not enabled.
         */
        @JvmStatic
        fun get(): EcoCratesApi =
            Bukkit.getServicesManager().load(EcoCratesApi::class.java) ?: error("EcoCrates is not enabled")
    }
}
