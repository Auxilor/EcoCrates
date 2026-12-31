package wiki.ecohub.ecocrates.api

import wiki.ecohub.ecocrates.api.crate.CratesManager
import wiki.ecohub.ecocrates.api.envoy.EnvoysManager
import wiki.ecohub.ecocrates.api.key.KeysManager
import wiki.ecohub.ecocrates.api.placed.PlacedCratesManager
import wiki.ecohub.ecocrates.api.pouch.PouchesManager
import wiki.ecohub.ecocrates.api.reward.RewardsManager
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
