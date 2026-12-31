package wiki.ecohub.ecocrates.crates.service.open

import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** The players with a roll playing now, who cannot start another open. */
class OpeningPlayers {
    private val opening: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    fun isOpening(player: Player): Boolean = opening.contains(player.uniqueId)

    fun add(player: Player) {
        opening.add(player.uniqueId)
    }

    fun remove(player: Player) {
        opening.remove(player.uniqueId)
    }
}
