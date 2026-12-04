package com.willfp.ecocrates.pouches.integration

import com.willfp.ecocrates.pouches.service.Pouch
import com.willfp.ecocrates.pouches.service.PouchItemTag
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.plugin.EcoPlugin

/** Right-click a held pouch to open it; sneak + right-click to preview it. */
class PouchListener(
    private val plugin: EcoPlugin,
    private val itemTag: PouchItemTag,
    private val findPouch: (String) -> Pouch?
) : Listener {
    @EventHandler
    fun handleUse(event: PlayerInteractEvent) {
        if (event.hand != EquipmentSlot.HAND) {
            return
        }

        if (event.action != Action.RIGHT_CLICK_AIR && event.action != Action.RIGHT_CLICK_BLOCK) {
            return
        }

        val player = event.player
        val held = player.inventory.itemInMainHand
        val pouchId = itemTag.read(held) ?: return

        event.isCancelled = true

        val pouch = findPouch(pouchId)

        if (pouch == null) {
            player.sendMessage(plugin.langYml.getMessage("invalid-pouch"))
            return
        }

        if (player.isSneaking && pouch.previewOnShift) {
            pouch.previewForPlayer(player)
            return
        }

        pouch.open(player, held)
    }
}
