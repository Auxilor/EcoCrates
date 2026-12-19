package wiki.ecohub.ecocrates.crates.integration

import wiki.ecohub.ecocrates.crates.service.open.OpeningPlayers
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent

/** Clears a quitting player's opening flag, so their roll stops ticking. */
class OpeningQuitListener(private val openingPlayers: OpeningPlayers) : Listener {
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        openingPlayers.remove(event.player)
    }
}
