package com.willfp.ecocrates.api.crate

/** The loaded crates. */
interface CratesManager {
    fun getCrates(): Collection<Crate>

    fun getCrate(id: String): Crate?
}
