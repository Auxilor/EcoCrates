package com.willfp.ecocrates.crates.service.roll

import wiki.ecohub.core.registry.Registrable

/** Makes one kind of roll animation, picked by a crate's or pouch's `roll` ID. */
abstract class RollFactory<T : Roll>(
    val id: String
) : Registrable {
    /** Whether this roll runs entirely in an inventory GUI, so it needs no world location. */
    open val isGuiRoll: Boolean = false

    /** The most rewards one open of this roll can give. [Int.MAX_VALUE] means unlimited. */
    open val maxRewards: Int = 1

    abstract fun create(options: RollOptions): T

    override fun getID(): String {
        return id
    }
}
