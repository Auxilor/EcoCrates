package com.willfp.ecocrates.api.event

import com.willfp.ecocrates.api.crate.Crate

/** An event about a crate. */
interface CrateEvent {
    /** The crate. */
    val crate: Crate
}
