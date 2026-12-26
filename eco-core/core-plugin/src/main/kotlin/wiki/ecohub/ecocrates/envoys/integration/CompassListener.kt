package wiki.ecohub.ecocrates.envoys.integration

import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyCompass
import wiki.ecohub.ecocrates.envoys.service.EnvoyCooldowns
import wiki.ecohub.ecocrates.envoys.service.EnvoyItemTags
import wiki.ecohub.ecocrates.envoys.service.compass.EnvoyCompasses
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.ecocrates.envoys.ui.CompassRenderer
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.plugin.EcoPlugin
import kotlin.math.ceil

private const val TICKS_PER_SECOND = 20

/**
 * Handles right-clicking an envoy compass item to activate its waypoint-tracking effect.
 *
 * `refusal`: Why the player can't use the compass right now, or null if they can.
 */
class CompassListener(
    private val plugin: EcoPlugin,
    private val sessions: EnvoySessions,
    private val cooldowns: EnvoyCooldowns,
    private val compasses: EnvoyCompasses,
    private val itemTags: EnvoyItemTags,
    private val findCategory: (String) -> EnvoyCategory?
) : Listener {
    /**
     * Refuse rather than burn the item on a blank locator bar. Uses the
     * exact same predicate as CompassRenderer so this can never approve
     * activation for a session the renderer would show nothing for.
     */
    @EventHandler
    fun handleUse(event: PlayerInteractEvent) {
        val isRightClick = event.action == Action.RIGHT_CLICK_AIR || event.action == Action.RIGHT_CLICK_BLOCK
        val player = event.player
        val held = player.inventory.itemInMainHand
        val category = itemTags.compassCategoryId(held)
            ?.takeIf { event.hand == EquipmentSlot.HAND && isRightClick }
            ?.let(findCategory)
        val compass = category?.compass?.takeIf { it.matches(held) }

        if (category != null && compass != null) {
            event.isCancelled = true
            use(player, category, compass)
        }
    }

    private fun use(player: Player, category: EnvoyCategory, compass: EnvoyCompass) {
        val refusal = refusal(player, category, compass)

        if (refusal != null) {
            player.sendMessage(refusal)
        } else if (compasses.activate(player, category)) {
            compass.price.pay(player)
            consumeOne(player)
            cooldowns.applyFlare(player, "compass:${category.id}", compass.cooldownTicks)

            player.sendMessage(
                plugin.langYml.getMessage("compass-activated")
                    .replace(oldValue = "%seconds%", newValue = (compass.durationTicks / TICKS_PER_SECOND).toString())
            )
        }
    }

    private fun refusal(player: Player, category: EnvoyCategory, compass: EnvoyCompass): String? {
        val lang = plugin.langYml
        val session = sessions.active
        val cooldown = cooldowns.remainingFlare(player, "compass:${category.id}")

        return when {
            session == null -> {
                lang.getMessage("envoy-not-active")
            }

            session.category.id != category.id -> {
                lang.getMessage("compass-wrong-envoy").withEnvoyPlaceholders(session.category)
            }

            compasses.isActive(player) -> {
                lang.getMessage("compass-already-active")
            }

            cooldown > 0 -> {
                val seconds = ceil(cooldown / TICKS_PER_SECOND.toDouble()).toInt()
                lang.getMessage("compass-on-cooldown").replace(oldValue = "%seconds%", newValue = seconds.toString())
            }

            session.spawns.none { spawn -> CompassRenderer.isVisibleFor(spawn, player, compass) } -> {
                lang.getMessage("compass-nothing-to-track")
            }

            !compass.price.canAfford(player) -> {
                lang.getMessage("compass-cannot-afford")
                    .replace(oldValue = "%price%", newValue = compass.price.getDisplay(player))
            }

            else -> {
                null
            }
        }
    }

    /** Compass time is never banked across a relog. */
    @EventHandler
    fun handleQuit(event: PlayerQuitEvent) {
        compasses.deactivate(event.player)
    }

    private fun consumeOne(player: Player) {
        val item = player.inventory.itemInMainHand
        item.amount -= 1
    }
}
