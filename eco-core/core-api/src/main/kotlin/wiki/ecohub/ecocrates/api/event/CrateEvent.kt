package wiki.ecohub.ecocrates.api.event

import wiki.ecohub.ecocrates.api.crate.Crate

/** An event about a crate. */
interface CrateEvent {
    /** The crate. */
    val crate: Crate
}
