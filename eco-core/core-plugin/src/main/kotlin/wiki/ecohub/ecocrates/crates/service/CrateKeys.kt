package wiki.ecohub.ecocrates.crates.service

import org.bukkit.Material
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

fun Crate.adjustVirtualKeys(player: OfflinePlayer, amount: Int) {
    sharedKey.adjustVirtualKeys(player, amount)
}

fun Crate.getVirtualKeys(player: OfflinePlayer): Int = sharedKey.getVirtualKeys(player)

fun Crate.hasVirtualKey(player: Player): Boolean = sharedKey.getVirtualKeys(player) > 0

fun Crate.hasPhysicalKey(player: Player): Boolean = sharedKey.matches(player.inventory.itemInMainHand)

fun Crate.usePhysicalKey(player: Player) {
    val itemStack = player.inventory.itemInMainHand
    if (sharedKey.matches(itemStack)) {
        itemStack.amount -= 1
        if (itemStack.amount == 0) {
            itemStack.type = Material.AIR
        }
    }
}

fun Crate.getOpens(player: OfflinePlayer): Int = definition.stats.getOpens(player)
