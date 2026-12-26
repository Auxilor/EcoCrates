package wiki.ecohub.ecocrates.envoys.integration

import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyCooldowns
import wiki.ecohub.ecocrates.envoys.service.EnvoyFlare
import wiki.ecohub.ecocrates.envoys.service.EnvoyItemTags
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.plugin.EcoPlugin
import kotlin.math.ceil
import wiki.ecohub.game.entity.runOwned

private const val TICKS_PER_SECOND = 20.0

/**
 * Handles right-clicking an envoy flare item to manually start that flare's envoy category.
 *
 * In `onStarted`: The category's own timer should keep running independently, so
 * undo the scheduler bookkeeping that start() just did.
 */
class FlareListener(
    private val plugin: EcoPlugin,
    private val sessions: EnvoySessions,
    private val cooldowns: EnvoyCooldowns,
    private val itemTags: EnvoyItemTags,
    private val findCategory: (String) -> EnvoyCategory?
) : Listener {
    /**
     * Check the price before consuming anything, so a player who can't
     * afford it keeps their flare.
     */
    @EventHandler
    fun handleUse(event: PlayerInteractEvent) {
        val isRightClick = event.action == Action.RIGHT_CLICK_AIR || event.action == Action.RIGHT_CLICK_BLOCK
        val player = event.player
        val held = player.inventory.itemInMainHand
        val category = itemTags.flareCategoryId(held)
            ?.takeIf { event.hand == EquipmentSlot.HAND && isRightClick }
            ?.let(findCategory)
        val flare = category?.flare?.takeIf { it.matches(held) }

        if (category != null && flare != null) {
            event.isCancelled = true
            use(player, category, flare)
        }
    }

    private fun use(player: Player, category: EnvoyCategory, flare: EnvoyFlare) {
        val lang = plugin.langYml
        val cooldown = cooldowns.remainingFlare(player, category.id)
        val refusal = when {
            sessions.isActive() -> {
                lang.getMessage("envoy-already-active")
            }

            cooldown > 0 -> {
                lang.getMessage("flare-on-cooldown")
                    .replace(oldValue = "%seconds%", newValue = ceil(cooldown / TICKS_PER_SECOND).toInt().toString())
            }

            !flare.price.canAfford(player) -> {
                lang.getMessage("flare-cannot-afford")
                    .replace(oldValue = "%price%", newValue = flare.price.getDisplay(player))
            }

            else -> {
                null
            }
        }

        if (refusal != null) {
            player.sendMessage(refusal)
        } else {
            sessions.start(category) { started ->
                player.runOwned(plugin) { onStarted(player, category, flare, started) }
            }
        }
    }

    private fun onStarted(player: Player, category: EnvoyCategory, flare: EnvoyFlare, started: Boolean) {
        if (!started) {
            player.sendMessage(plugin.langYml.getMessage("envoy-start-failed"))
        } else {
            onStartedSuccessfully(player, category, flare)
        }
    }

    private fun onStartedSuccessfully(player: Player, category: EnvoyCategory, flare: EnvoyFlare) {
        val categoryId = category.id

        flare.price.pay(player)
        consumeOne(player)
        cooldowns.applyFlare(player, categoryId, flare.cooldownTicks)

        if (!flare.resetsSchedule) {
            sessions.timers.clearStartMark(categoryId)
        }

        player.sendMessage(
            plugin.langYml.getMessage("envoy-started")
                .withEnvoyPlaceholders(category)
                .replace(oldValue = "%amount%", newValue = sessions.remaining().toString())
        )
    }

    private fun consumeOne(player: Player) {
        val item = player.inventory.itemInMainHand
        item.amount -= 1
    }
}
