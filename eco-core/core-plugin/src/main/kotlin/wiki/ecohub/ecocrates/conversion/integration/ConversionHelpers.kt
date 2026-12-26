@file:Suppress("DEPRECATION")

package wiki.ecohub.ecocrates.conversion.integration

import wiki.ecohub.config.Config
import wiki.ecohub.config.section.TransientConfig

private const val DEFAULT_DISPLAY_WEIGHT = 25
private const val PREVIEW_ROWS = 6
private const val KEYGUI_COLUMN = 3
private const val DEFAULT_PAY_TO_OPEN_PRICE = 5000
private const val DEFAULT_HEIGHT = 1.5
private const val RANDOM_REWARD_DELAY = 30
private const val HOLOGRAM_TICKS = 100
private const val PREVIEW_FIRST_ROW = 2
private const val PREVIEW_FIRST_COLUMN = 2
private const val PREVIEW_COLUMNS = 6

object ConversionHelpers {
    /**
     * The preview (row, column) for the [index]th converted reward: six per row, from row 2 column 2,
     * going back to row 2 after [rows] rows.
     */
    fun previewSlot(index: Int, rows: Int = Int.MAX_VALUE): Pair<Int, Int> =
        PREVIEW_FIRST_ROW + index / PREVIEW_COLUMNS % rows to PREVIEW_FIRST_COLUMN + index % PREVIEW_COLUMNS

    fun createEmptyReward(): Config = configOf(
        "commands" to mutableListOf<String>(),
        "items" to mutableListOf("stone"),
        "messages" to mutableListOf<String>(),
        "weight" to configOf(
            "permission-multipliers" to true,
            "actual" to 1,
            "display" to DEFAULT_DISPLAY_WEIGHT
        ),
        "max-wins" to -1,
        "display" to configOf(
            "name" to "Unknown Reward",
            "item" to "stone",
            "lore" to emptyList<String>()
        )
    )

    fun createEmptyCrate(): Config = configOf(
        "name" to "default",
        "roll" to "csgo",
        "can-reroll" to false,
        "preview" to emptyPreview(),
        "key" to configOf(
            "item" to "tripwire_hook unbreaking:1 hide_enchants name:\"&aDefault Crate Key\"",
            "lore" to emptyList<String>()
        ),
        "keygui" to configOf(
            "enabled" to true,
            "item" to "tripwire_hook unbreaking:1 hide_enchants name:\"Default Crate\"",
            "lore" to emptyList<String>(),
            "row" to 2,
            "column" to KEYGUI_COLUMN,
            "right-click-previews" to true,
            "left-click-opens" to true,
            "shift-left-click-messsage" to emptyList<String>()
        ),
        "pay-to-open" to configOf("enabled" to false, "price" to DEFAULT_PAY_TO_OPEN_PRICE),
        "placed" to emptyPlaced(),
        "open" to configOf(
            "messages" to mutableListOf("Good luck!"),
            "broadcasts" to mutableListOf("%player%&f is opening the Default Crate!"),
            "commands" to mutableListOf<String>(),
            "sounds" to emptyList<Config>()
        ),
        "finish" to configOf(
            "messages" to mutableListOf("You won %reward%&f!"),
            "broadcasts" to mutableListOf("%player%&f won %reward%&f from the Default Crate!"),
            "commands" to mutableListOf<String>(),
            "fireworks" to emptyList<Config>(),
            "sounds" to emptyList<Config>()
        ),
        "rewards" to emptyList<String>()
    )

    private fun emptyPreview(): Config = configOf(
        "title" to "Default Crate",
        "mask" to configOf(
            "items" to emptyList<String>(),
            "pattern" to MutableList(PREVIEW_ROWS) { "000000000" }
        ),
        "rewards" to emptyList<Config>()
    )

    private fun emptyPlaced(): Config = configOf(
        "random-reward" to configOf(
            "enabled" to true,
            "height" to DEFAULT_HEIGHT,
            "delay" to RANDOM_REWARD_DELAY,
            "name" to ""
        ),
        "particles" to mutableListOf(configOf("particle" to "flame", "animation" to "spiral")),
        "hologram" to configOf(
            "height" to DEFAULT_HEIGHT,
            "ticks" to HOLOGRAM_TICKS,
            "frames" to emptyList<Config>()
        )
    )

    private fun configOf(vararg entries: Pair<String, Any>): Config {
        val config = TransientConfig()
        for ((key, value) in entries) {
            config[key] = value
        }
        return config
    }
}
