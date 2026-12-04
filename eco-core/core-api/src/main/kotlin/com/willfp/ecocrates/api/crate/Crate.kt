package com.willfp.ecocrates.api.crate

/** A crate from the `crates/` folder. */
interface Crate {
    val id: String

    /** The formatted name. */
    val name: String
}
