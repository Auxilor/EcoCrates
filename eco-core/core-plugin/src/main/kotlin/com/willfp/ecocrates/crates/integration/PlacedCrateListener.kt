package com.willfp.ecocrates.crates.integration

import com.willfp.ecocrates.crates.service.OpenMethod
import com.willfp.ecocrates.crates.service.getVirtualKeys
import com.willfp.ecocrates.crates.service.hasPhysicalKey
import com.willfp.ecocrates.crates.service.openPlaced
import com.willfp.ecocrates.crates.service.openPlacedAll
import com.willfp.ecocrates.crates.service.placed.PlacedCrates
import org.bukkit.GameMode
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.player.PlayerInteractEvent
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class PlacedCrateListener(
    private val plugin: EcoPlugin,
    private val placedCrates: PlacedCrates
) : Listener {
    // Janky fix to interact events firing twice
    private val preventDoubles: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    @EventHandler
    fun handleClick(event: PlayerInteractEvent) {
        val player = event.player
        val block = event.clickedBlock ?: return

        if (!preventDoubles.add(player.uniqueId)) {
            return
        }

        try {
            clickPlacedCrate(event, player, block)
        } finally {
            plugin.scheduler.on(player)
                .onRetired { preventDoubles.remove(player.uniqueId) }
                .run { preventDoubles.remove(player.uniqueId) }
        }
    }

    private fun clickPlacedCrate(event: PlayerInteractEvent, player: Player, block: Block) {
        val crate = placedCrates.getCrateAt(block.location) ?: return

        val hasPhysicalKey = crate.hasPhysicalKey(player)
        val hasVirtualKey = crate.getVirtualKeys(player) > 0
        val openMethod = if (hasPhysicalKey) {
            OpenMethod.PHYSICAL_KEY
        } else if (hasVirtualKey) {
            OpenMethod.VIRTUAL_KEY
        } else {
            OpenMethod.MONEY
        }

        // Fix breaking
        val isCreativeBreak = player.gameMode == GameMode.CREATIVE
            && player.isSneaking
            && event.action == Action.LEFT_CLICK_BLOCK

        if (player.isSneaking && event.action == Action.RIGHT_CLICK_BLOCK) {
            event.isCancelled = true

            if (hasPhysicalKey && crate.isShiftRightClickOpenAllEnabled) {
                crate.openPlacedAll(player, block.location, OpenMethod.PHYSICAL_KEY)
            }
        } else if (!isCreativeBreak) {
            when (event.action) {
                Action.LEFT_CLICK_BLOCK -> crate.previewForPlayer(player)
                Action.RIGHT_CLICK_BLOCK -> crate.openPlaced(player, block.location, openMethod)
                Action.LEFT_CLICK_AIR, Action.RIGHT_CLICK_AIR, Action.PHYSICAL -> return
            }

            event.isCancelled = true
        }
    }

    @EventHandler
    fun handleBreak(event: BlockBreakEvent) {
        val player = event.player
        val block = event.block

        placedCrates.getCrateAt(block.location) ?: return

        event.isCancelled = true

        if (!player.hasPermission("ecocrates.break") || !player.isSneaking) {
            player.sendMessage(plugin.langYml.getMessage("cannot-break-crate"))
            return
        }

        placedCrates.removeCrate(block.location)
        player.sendMessage(plugin.langYml.getMessage("removed-crate"))
    }
}
