package com.willfp.ecocrates.envoys.integration

import com.willfp.ecocrates.envoys.service.EnvoyCategory
import com.willfp.ecocrates.envoys.service.EnvoyCooldowns
import com.willfp.ecocrates.envoys.service.EnvoyFlare
import com.willfp.ecocrates.envoys.service.EnvoyItemTags
import com.willfp.ecocrates.envoys.service.session.EnvoySessions
import com.willfp.ecocrates.envoys.ui.withEnvoyPlaceholders
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned

/** Handles right-clicking an envoy flare item to manually start that flare's envoy category. */
class FlareListener(
    private val plugin: EcoPlugin,
    private val sessions: EnvoySessions,
    private val cooldowns: EnvoyCooldowns,
    private val itemTags: EnvoyItemTags,
    private val findCategory: (String) -> EnvoyCategory?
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
        val categoryId = itemTags.flareCategoryId(held) ?: return
        val category = findCategory(categoryId) ?: return
        val flare = category.flare ?: return

        if (!flare.matches(held)) {
            return
        }

        event.isCancelled = true

        if (sessions.isActive()) {
            player.sendMessage(plugin.langYml.getMessage("envoy-already-active"))
            return
        }

        val cooldown = cooldowns.remainingFlare(player, categoryId)

        if (cooldown > 0) {
            player.sendMessage(
                plugin.langYml.getMessage("flare-on-cooldown")
                    .replace("%seconds%", Math.ceil(cooldown / 20.0).toInt().toString())
            )
            return
        }

        // Check the price before consuming anything, so a player who can't
        // afford it keeps their flare.
        if (!flare.price.canAfford(player)) {
            player.sendMessage(
                plugin.langYml.getMessage("flare-cannot-afford")
                    .replace("%price%", flare.price.getDisplay(player))
            )
            return
        }

        sessions.start(category) { started ->
            player.runOwned(plugin) { onStarted(player, category, flare, started) }
        }
    }

    private fun onStarted(player: Player, category: EnvoyCategory, flare: EnvoyFlare, started: Boolean) {
        val categoryId = category.id

        if (!started) {
            player.sendMessage(plugin.langYml.getMessage("envoy-start-failed"))
            return
        }

        flare.price.pay(player)
        consumeOne(player)
        cooldowns.applyFlare(player, categoryId, flare.cooldownTicks)

        if (!flare.resetsSchedule) {
            // The category's own timer should keep running independently, so
            // undo the scheduler bookkeeping that start() just did.
            sessions.clearStartMark(categoryId)
        }

        player.sendMessage(
            plugin.langYml.getMessage("envoy-started")
                .withEnvoyPlaceholders(category)
                .replace("%amount%", sessions.remaining().toString())
        )
    }

    private fun consumeOne(player: Player) {
        val item = player.inventory.itemInMainHand
        item.amount -= 1
    }
}
