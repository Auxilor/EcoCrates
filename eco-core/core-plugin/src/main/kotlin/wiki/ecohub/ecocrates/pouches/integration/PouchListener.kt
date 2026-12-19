package wiki.ecohub.ecocrates.pouches.integration

import wiki.ecohub.ecocrates.pouches.service.Pouch
import wiki.ecohub.ecocrates.pouches.service.PouchItemTag
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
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
        val isRightClick = event.action == Action.RIGHT_CLICK_AIR || event.action == Action.RIGHT_CLICK_BLOCK
        val player = event.player
        val held = player.inventory.itemInMainHand
        val pouchId = itemTag.read(held)?.takeIf { event.hand == EquipmentSlot.HAND && isRightClick }

        if (pouchId != null) {
            event.isCancelled = true
            use(player, held, findPouch(pouchId))
        }
    }

    private fun use(player: Player, held: ItemStack, pouch: Pouch?) {
        when {
            pouch == null -> player.sendMessage(plugin.langYml.getMessage("invalid-pouch"))
            player.isSneaking && pouch.previewOnShift -> pouch.previewForPlayer(player)
            else -> pouch.open(player, held)
        }
    }
}
