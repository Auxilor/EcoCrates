package com.willfp.ecocrates.core.api

import com.willfp.ecocrates.api.EcoCratesApi
import com.willfp.ecocrates.api.crate.CratesManager

/** The API, as registered with the services manager. */
class EcoCratesServices(
    override val crates: CratesManager
) : EcoCratesApi
