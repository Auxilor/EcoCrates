package wiki.ecohub.ecocrates.crates.ui

import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.getPriceToOpenDisplay
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot

/**
 * The menu shown before a player pays to open a crate. Nothing is charged by this menu:
 * [onConfirm] runs the normal open flow, which checks and charges the price itself.
 */
class PayToOpenConfirmMenu(private val plugin: EcoPlugin) {
    fun open(crate: Crate, player: Player, onConfirm: () -> Unit) {
        val priceDisplay = crate.getPriceToOpenDisplay(player)

        fun String.withPlaceholders() = this
            .replace(oldValue = "%crate%", newValue = crate.name)
            .replace(oldValue = "%price%", newValue = priceDisplay)

        val menu = menu(plugin.configYml.getGUIRows(PATH)) {
            setMask(plugin.configYml, PATH)

            setTitle(plugin.configYml.getFormattedString("$PATH.title").withPlaceholders())

            addCustomSlots(plugin.configYml, PATH)

            addButton("$PATH.confirm", String::withPlaceholders) {
                player.closeInventory()
                onConfirm()
            }

            addButton("$PATH.cancel", String::withPlaceholders) {
                player.closeInventory()
            }
        }

        menu.open(player)
    }

    private fun MenuBuilder.addButton(
        buttonPath: String,
        withPlaceholders: String.() -> String,
        onClick: () -> Unit
    ) {
        val item = ItemStackBuilder(Items.lookup(plugin.configYml.getString("$buttonPath.item")))
            .addLoreLines(plugin.configYml.getStrings("$buttonPath.lore").map { it.withPlaceholders() })
            .setDisplayName(plugin.configYml.getString("$buttonPath.name").withPlaceholders())
            .build()

        for (location in plugin.configYml.getSlotLocations(buttonPath)) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot(item) {
                    onLeftClick { _, _, _ -> onClick() }
                }
            )
        }
    }

    private companion object {
        const val PATH = "pay-to-open-confirm"
    }
}
