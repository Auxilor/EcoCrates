package wiki.ecohub.ecocrates.api.crate

/** How an open was paid for. */
enum class OpenMethodType(
    /** The name used in configs and libreforge. */
    val id: String
) {
    /** Opened with a physical key item. */
    PHYSICAL_KEY("physical_key"),
    /** Opened with a virtual key. */
    VIRTUAL_KEY("virtual_key"),
    /** Opened by paying money. */
    MONEY("money"),
    /** Opened some other way, such as by force. */
    OTHER("other")
}
