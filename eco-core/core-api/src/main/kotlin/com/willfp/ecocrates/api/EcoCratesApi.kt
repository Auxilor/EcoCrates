package com.willfp.ecocrates.api

import com.willfp.ecocrates.api.crate.CratesManager
import org.bukkit.Bukkit

/** The EcoCrates API, registered with the Bukkit services manager while EcoCrates is enabled. */
interface EcoCratesApi {
    val crates: CratesManager

    companion object {
        @JvmStatic
        fun get(): EcoCratesApi =
            Bukkit.getServicesManager().load(EcoCratesApi::class.java) ?: error("EcoCrates is not enabled")
    }
}
