package com.willfp.ecocrates.crates.service

import com.willfp.ecocrates.api.crate.CratesManager
import com.willfp.ecocrates.api.crate.Crate as CrateApi

/** The API view of the loaded crates. */
class CrateCatalogue(
    private val all: () -> Collection<CrateApi>,
    private val find: (String) -> CrateApi?
) : CratesManager {
    override fun getCrates(): Collection<CrateApi> = all()

    override fun getCrate(id: String): CrateApi? = find(id)
}
