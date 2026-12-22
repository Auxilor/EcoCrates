package wiki.ecohub.ecocrates.crates.ui.reroll

import wiki.ecohub.ecocrates.crates.service.open.OpenPick
import wiki.ecohub.ecocrates.crates.service.open.OpenSession
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot

/**
 * The menu offered after a roll to accept the reward of one pick or pay to roll that pick again.
 *
 * On a reroll, affordability is re-checked because the balance may have changed since the menu opened.
 * The flag is set before closing because onClose runs inside closeInventory, and the menu closes so the
 * roll animation plays without it.
 */
class ReRollMenu(private val plugin: EcoPlugin) {

    fun open(session: OpenSession, pick: OpenPick) {
        val player = session.player

        val price = session.sessionSource.rerollPrice(pick)
        val priceDisplay = price.getDisplay(player)

        val menu = menu(plugin.configYml.getGUIRows("reroll")) {
            setMask(plugin.configYml, "reroll")

            setTitle(plugin.configYml.getFormattedString("reroll.title"))

            for (location in plugin.configYml.getSlotLocations("reroll.accept")) {
                setSlot(
                    row = location.row,
                    column = location.column,
                    slot = slot(pick.reward.getDisplay(player, session.source)) {
                        onLeftClick { _, _, _ ->
                            player.setMetadata(META_KEY, plugin.metadataValueFactory.create(true))
                            player.closeInventory()
                            session.accept(pick)
                        }
                    }
                )
            }

            for (location in plugin.configYml.getSlotLocations("reroll.reroll")) {
                setSlot(
                    row = location.row,
                    column = location.column,
                    slot = slot(rerollItem(priceDisplay)) {
                        onLeftClick { _, _, _ ->
                            reroll(session, pick, price)
                        }
                    }
                )
            }

            onClose { _, _ ->
                if (player.hasMetadata(META_KEY)) {
                    player.removeMetadata(META_KEY, plugin)
                } else {
                    plugin.scheduler.onEntity(player)
                        .onRetired { session.accept(pick) }
                        .runLater(1) { session.accept(pick) }
                }
            }
        }

        menu.open(player)
    }

    private fun rerollItem(priceDisplay: String): ItemStack =
        ItemStackBuilder(Items.lookup(plugin.configYml.getString("reroll.reroll.item")))
            .addLoreLines(
                plugin.configYml.getStrings("reroll.reroll.lore")
                    .map { it.replace(oldValue = "%price%", newValue = priceDisplay) }
            )
            .setDisplayName(
                plugin.configYml.getString("reroll.reroll.name")
                    .replace(oldValue = "%price%", newValue = priceDisplay)
            )
            .build()

    private fun reroll(session: OpenSession, pick: OpenPick, price: ConfiguredPrice) {
        val player = session.player
        val canAfford = price.canAfford(player)

        player.setMetadata(META_KEY, plugin.metadataValueFactory.create(true))
        player.closeInventory()

        val started = canAfford && session.reroll(pick)

        if (started) {
            price.pay(player)
        } else {
            session.accept(pick)
        }
    }

    private companion object {
        const val META_KEY = "ecocrates-reroll-fix"
    }
}
