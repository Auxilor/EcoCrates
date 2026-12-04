package com.willfp.ecocrates.api.event

import com.willfp.ecocrates.api.crate.Crate

interface CrateEvent {
    val crate: Crate
}
