package com.willfp.ecocrates.event

import com.willfp.ecocrates.crates.service.Crate

interface CrateEvent {
    val crate: Crate
}
