package wiki.ecohub.ecocrates.crates.service.open

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned
import java.util.Collections
import java.util.UUID

/**
 * Registry of in-flight rolls, keyed by player.
 *
 * eco cancels every plugin task before handleDisable and handleReload run, so
 * a roll ticker cannot finish itself there.
 */
class ActiveRolls(
    private val plugin: EcoPlugin,
    private val openSessions: OpenSessions
) {
    private class ActiveRoll(val player: Player, val finalize: (Boolean) -> Unit)

    private val active: MutableMap<UUID, ActiveRoll> = Collections.synchronizedMap(LinkedHashMap())

    fun register(player: Player, finalize: (Boolean) -> Unit) {
        active[player.uniqueId] = ActiveRoll(player, finalize)
    }

    fun unregister(player: Player) {
        active.remove(player.uniqueId)
    }

    /**
     * Force-finishes every active roll, queueing the rewards for next join
     * instead of giving them immediately when [queueForLater] is set.
     *
     * Each roll is finished on its player's region, as finishing touches the player.
     * Opens still in progress between rolls are finished afterwards through [OpenSessions].
     */
    fun finalizeAll(queueForLater: Boolean) {
        val snapshot = synchronized(active) { active.keys.toList() }

        for (uuid in snapshot) {
            val roll = active.remove(uuid) ?: continue

            roll.player.runOwned(plugin) {
                runCatching { roll.finalize(queueForLater) }.onFailure { error ->
                    plugin.logger.warning(
                        "Error while force-finishing a crate roll: " +
                            "${error.javaClass.simpleName}: ${error.message.orEmpty()}"
                    )
                }
            }
        }

        openSessions.finalizeAll(queueForLater)
    }
}
