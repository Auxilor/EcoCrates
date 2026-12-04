package com.willfp.ecocrates.envoys.ui

import com.willfp.ecocrates.envoys.service.EnvoyCategory
import com.willfp.ecocrates.envoys.service.EnvoyCompass
import com.willfp.ecocrates.envoys.service.compass.ActiveCompass
import com.willfp.ecocrates.envoys.service.compass.EnvoyCompasses
import com.willfp.ecocrates.envoys.service.session.EnvoySessions
import com.willfp.ecocrates.envoys.service.session.SpawnedEnvoy
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.ui.display.Waypoints

/** Draws/updates the waypoints an active [ActiveCompass] shows on a player's locator bar. */
class CompassRenderer(
    private val plugin: EcoPlugin,
    private val sessions: EnvoySessions,
    private val compasses: EnvoyCompasses,
    private val findCategory: (String) -> EnvoyCategory?
) {
    /**
     * Brings every active compass's locator bar in line with what the player
     * should currently see, sending only the differences.
     */
    fun refresh() {
        val session = sessions.active ?: return

        for (player in Bukkit.getOnlinePlayers()) {
            val compass = compasses.get(player) ?: continue

            if (compass.categoryId != session.category.id) {
                // The session changed under them; stop tracking rather than
                // point at crates from an envoy their compass isn't for.
                compasses.deactivate(player)
                continue
            }

            player.runOwned(plugin) { refreshFor(player, compass) }
        }
    }

    private fun refreshFor(player: Player, compass: ActiveCompass) {
        if (compasses.get(player) !== compass) {
            return
        }

        val session = sessions.active ?: return
        val category = findCategory(compass.categoryId) ?: return
        val settings = category.compass ?: return

        val target = session.spawns
            .filter { isVisibleFor(it, player, settings) }
            .sortedBy { it.centeredLocation.distanceSquared(player.location) }
            .take(settings.maxTracked)

        val targetIds = target.map { it.waypointId }.toSet()

        // Remove markers for crates that were collected, went out of range,
        // or got pushed out of the nearest-N window.
        for (waypointId in compass.shownWaypoints.toList()) {
            if (waypointId in targetIds) {
                continue
            }

            Waypoints.hide(player, waypointId)
            compass.shownWaypoints.remove(waypointId)
        }

        for (spawn in target) {
            if (spawn.waypointId in compass.shownWaypoints) {
                continue
            }

            show(player, spawn)
            compass.shownWaypoints.add(spawn.waypointId)
        }
    }

    private fun show(player: Player, spawn: SpawnedEnvoy) {
        Waypoints.show(
            player,
            spawn.waypointId,
            spawn.centeredLocation,
            spawn.rarity.compassColor
        )
    }

    companion object {
        /**
         * The single source of truth for whether a spawn should show up on a
         * player's compass: same rarity flag, same world, and within range.
         * [CompassListener] uses this to decide whether there is anything to
         * activate on before consuming the compass, so it can never drift from
         * what actually gets rendered below.
         */
        fun isVisibleFor(spawn: SpawnedEnvoy, player: Player, settings: EnvoyCompass): Boolean =
            spawn.rarity.showOnCompass &&
                spawn.blockLocation.world == player.world &&
                (settings.range <= 0 || spawn.centeredLocation.distance(player.location) <= settings.range)
    }
}
