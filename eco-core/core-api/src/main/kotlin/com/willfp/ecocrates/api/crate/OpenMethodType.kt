package com.willfp.ecocrates.api.crate

/** How an open was paid for. [id] is the name used in configs and libreforge. */
enum class OpenMethodType(val id: String) {
    PHYSICAL_KEY("physical_key"),
    VIRTUAL_KEY("virtual_key"),
    MONEY("money"),
    OTHER("other")
}
