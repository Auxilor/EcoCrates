package wiki.ecohub.ecocrates.keys.ui

import wiki.ecohub.ecocrates.keys.service.KeyItemTag
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.DisplayContext
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.display.DisplayPriority
import wiki.ecohub.ui.text.StringUtils

/** Adds a key's configured lore above the item's own lore, for keys that are not another plugin's item. */
class KeyDisplay(
    plugin: EcoPlugin,
    private val itemTag: KeyItemTag
) : DisplayModule(plugin, DisplayPriority.LOW) {
    override fun display(context: DisplayContext) {
        val sharedKey = itemTag.read(context.getItemStack()) ?: return

        if (sharedKey.isCustomItem) {
            return
        }

        context.getLore().prepend(
            sharedKey.lore.map { StringUtils.formatToRichComponent(it, context.getPlaceholderContext()) }
        )
    }
}
