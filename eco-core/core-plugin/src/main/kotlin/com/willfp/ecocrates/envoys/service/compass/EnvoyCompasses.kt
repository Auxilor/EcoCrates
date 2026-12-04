package com.willfp.ecocrates.envoys.service.compass

import com.willfp.ecocrates.envoys.service.EnvoyCategory
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.getAttribute
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.ui.display.Waypoints
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Tracks which players currently have a compass running.
 *
 * State is in-memory only and is dropped on quit, on session end, and on
 * plugin disable - compass time is never banked across a relog.
 */
class EnvoyCompasses(private val plugin: EcoPlugin) {
    private val active = ConcurrentHashMap<UUID, ActiveCompass>()

    fun get(player: Player): ActiveCompass? = active[player.uniqueId]

    fun isActive(player: Player): Boolean = active.containsKey(player.uniqueId)

    /**
     * Starts tracking for a player. The caller is responsible for having
     * already checked cooldown, price and that there is something to track.
     */
    fun activate(player: Player, category: EnvoyCategory): Boolean {
        val compass = category.compass ?: return false

        if (active.containsKey(player.uniqueId)) {
            return false
        }

        val attribute = player.getAttribute("minecraft:waypoint_receive_range")
        val previous = attribute?.baseValue

        // The client only renders waypoints within its receive range, so a
        // compass with a 500 block range is useless until this is raised.
        attribute?.baseValue = if (compass.range <= 0) {
            MAX_RECEIVE_RANGE
        } else {
            compass.range.toDouble()
        }

        active[player.uniqueId] = ActiveCompass(category.id, compass.durationTicks, previous)

        return true
    }

    /** Clears a player's waypoints and restores their receive range, on the player's region. */
    fun deactivate(player: Player) {
        val compass = active.remove(player.uniqueId) ?: return

        player.runOwned(plugin) { restore(player, compass) }
    }

    private fun restore(player: Player, compass: ActiveCompass) {
        for (waypointId in compass.shownWaypoints) {
            Waypoints.hide(player, waypointId)
        }

        compass.shownWaypoints.clear()

        val attribute = player.getAttribute("minecraft:waypoint_receive_range")

        // Restore whatever the player had before, so the compass never
        // permanently changes their attributes.
        if (compass.previousReceiveRange != null) {
            attribute?.baseValue = compass.previousReceiveRange
        } else {
            attribute?.let { it.baseValue = it.defaultValue }
        }
    }

    fun deactivateAll() {
        for (uuid in active.keys.toList()) {
            val player = Bukkit.getPlayer(uuid)

            if (player == null) {
                active.remove(uuid)
                continue
            }

            deactivate(player)
        }
    }

    /** Counts down every active compass, ending those that expire. */
    fun tickCountdown() {
        for ((uuid, compass) in active.toList()) {
            compass.ticksRemaining--

            if (compass.ticksRemaining > 0) {
                continue
            }

            val player = Bukkit.getPlayer(uuid)

            if (player == null) {
                active.remove(uuid)
                continue
            }

            deactivate(player)
            player.sendMessage(plugin.langYml.getMessage("compass-expired"))
        }
    }

    private companion object {
        const val MAX_RECEIVE_RANGE = 60_000_000.0
    }
}
