package wiki.ecohub.ecocrates.keys.ui

import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.openAllWithMethod
import wiki.ecohub.ecocrates.keys.service.SharedKey
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPage
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.page.PageBuilder
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.ui.text.formatEco

/** `/crates keys`: every key with a `keygui` slot, paged, built from config.yml `keygui`. */
class KeyMenu(
    private val plugin: EcoPlugin,
    private val keys: () -> Collection<SharedKey>,
    private val findCrate: (String) -> Crate?
) {
    @Volatile
    private var menu: Menu? = null

    fun update() {
        val keysByPage = keys()
            .filter { it.menu.isEnabled }
            .groupBy { it.menu.page }

        val maxPage = (keysByPage.keys.maxOrNull() ?: 1).coerceAtLeast(1)

        val pageChangeSound = PlayableSound.create(plugin.configYml.getSubsection("keygui.page-change-sound"))

        menu = menu(plugin.configYml.getGUIRows("keygui")) {
            setTitle(plugin.configYml.getFormattedString("keygui.title"))

            maxPages(maxPage)

            addPageChanger(plugin.configYml, "keygui.forwards-arrow", PageChanger.Direction.FORWARDS, pageChangeSound)
            addPageChanger(plugin.configYml, "keygui.backwards-arrow", PageChanger.Direction.BACKWARDS, pageChangeSound)

            for (page in 1..maxPage) {
                addPage(page) {
                    setMask(plugin.configYml, "keygui")

                    addCustomSlots(plugin.configYml, "keygui")

                    for (key in keysByPage[page].orEmpty()) {
                        addKey(key)
                    }
                }
            }
        }
    }

    fun open(player: Player) {
        val built = menu ?: run {
            update()
            menu
        }

        built?.open(player)
    }

    private fun PageBuilder.addKey(key: SharedKey) {
        val clicks = key.menu.clicks

        setSlot(
            row = key.menu.position.first,
            column = key.menu.position.second,
            slot = slot(key.menu.icon) {
                onLeftClick { event, _, _ ->
                    if (clicks.leftClickOpens) {
                        val player = event.whoClicked as Player
                        findCrate(clicks.crateId)?.let { crate ->
                            player.closeInventory()
                            crate.openWithMethod(player, OpenMethod.VIRTUAL_KEY)
                        }
                    }
                }

                onRightClick { event, _, _ ->
                    if (clicks.rightClickPreviews) {
                        val player = event.whoClicked as Player
                        findCrate(clicks.crateId)?.let { crate ->
                            player.closeInventory()
                            crate.previewForPlayer(player)
                        }
                    }
                }

                onShiftLeftClick { event, _, _ ->
                    event.whoClicked.closeInventory()
                    clicks.shiftLeftMessage.forEach { event.whoClicked.sendMessage(it) }
                }

                onShiftRightClick { event, _, _ ->
                    if (clicks.shiftRightOpensAll) {
                        val player = event.whoClicked as Player
                        findCrate(clicks.crateId)?.let { crate ->
                            player.closeInventory()
                            crate.openAllWithMethod(player, OpenMethod.VIRTUAL_KEY)
                        }
                    }
                }

                setUpdater { player, _, previous ->
                    val meta = previous.itemMeta

                    if (meta != null) {
                        meta.lore = key.menu.lore
                            .map { it.replace(oldValue = "%keys%", newValue = key.getVirtualKeys(player).toString()) }
                            .map { it.formatEco(player) }
                        previous.itemMeta = meta
                    }

                    previous
                }
            }
        )
    }
}
