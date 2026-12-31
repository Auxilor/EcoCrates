package wiki.ecohub.ecocrates.crates.service

import org.bukkit.entity.Player
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.core.price.Prices

/**
 * Opening a crate for money instead of a key.
 *
 * [format] How the price is shown, with `%value_commas%` style placeholders.
 */
class PayToOpen(
    val isEnabled: Boolean,
    val price: Double,
    val currency: String,
    private val format: String
) {
    fun display(player: Player): String =
        ConfiguredPrice(Prices.create(expression = price.toString(), priceName = currency), format).getDisplay(player)
}
