package wiki.ecohub.ecocrates.envoys.ui

import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyCompass
import wiki.ecohub.ecocrates.envoys.service.compass.ActiveCompass
import wiki.ecohub.ecocrates.envoys.service.compass.EnvoyCompasses
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.ecocrates.envoys.service.session.SpawnedEnvoy
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.ui.display.Waypoints

/**
 * Draws/updates the waypoints an active [ActiveCompass] shows on a player's locator bar.
 *
 * In `refreshFor`: Remove markers for crates that were collected, went out of range,
 * or got pushed out of the nearest-N window.
 */
class CompassRenderer(
    private val plugin: EcoPlugin,
    private val sessions: EnvoySessions,
    private val compasses: EnvoyCompasses,
    private val findCategory: (String) -> EnvoyCategory?
) {
    /**
     * Brings every active compass's locator bar in line with what the player
     * should currently see, sending only the differences.
     *
     * The session changed under them; stop tracking rather than
     * point at crates from an envoy their compass isn't for.
     */
    fun refresh() {
        val session = sessions.active ?: return

        for (player in Bukkit.getOnlinePlayers()) {
            val compass = compasses.get(player)

            if (compass != null && compass.categoryId != session.category.id) {
                compasses.deactivate(player)
            } else if (compass != null) {
                player.runOwned(plugin) { refreshFor(player, compass) }
            }
        }
    }

    private fun refreshFor(player: Player, compass: ActiveCompass) {
        val session = sessions.active?.takeIf { compasses.get(player) === compass }
        val settings = session?.let { findCategory(compass.categoryId)?.compass }

        if (session != null && settings != null) {
            val target = session.spawns
                .asSequence()
                .filter { isVisibleFor(it, player, settings) }
                .sortedBy { it.centeredLocation.distanceSquared(player.location) }
                .take(settings.maxTracked)
                .toList()

            val targetIds = target.map { it.waypointId }.toSet()

            for (waypointId in compass.shownWaypoints.filter { it !in targetIds }) {
                Waypoints.hide(player, waypointId)
                compass.shownWaypoints.remove(waypointId)
            }

            for (spawn in target.filter { it.waypointId !in compass.shownWaypoints }) {
                show(player, spawn)
                compass.shownWaypoints.add(spawn.waypointId)
            }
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
        private val hasLocatorBar = Prerequisite.hasVersion(major = 1, minor = 21, patch = 6)

        /**
         * The single source of truth for whether a spawn should show up on a
         * player's compass: same rarity flag, same world, and within range.
         * [CompassListener] uses this to decide whether there is anything to
         * activate on before consuming the compass, so it can never drift from
         * what actually gets rendered below. Nothing shows before 1.21.6, which added the locator bar.
         */
        fun isVisibleFor(spawn: SpawnedEnvoy, player: Player, settings: EnvoyCompass): Boolean =
            hasLocatorBar.isMet &&
                spawn.rarity.showOnCompass &&
                spawn.blockLocation.world == player.world &&
                (settings.range <= 0 || spawn.centeredLocation.distance(player.location) <= settings.range)
    }
}
