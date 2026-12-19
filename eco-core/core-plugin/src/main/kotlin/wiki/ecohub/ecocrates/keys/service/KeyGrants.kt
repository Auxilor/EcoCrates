package wiki.ecohub.ecocrates.keys.service

import wiki.ecohub.ecocrates.core.persistence.takePending
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.player.profile

/** Gives a joining player the physical keys queued for them while they were offline. */
class KeyGrants(
    private val plugin: EcoPlugin,
    private val keys: () -> Collection<SharedKey>
) {
    fun grantPending(player: Player) {
        for (key in keys()) {
            val toGet = player.profile.takePending(key.toGetKey)

            if (toGet > 0) {
                DropQueue(player)
                    .addItems(List(toGet) { key.createItem(player) })
                    .forceTelekinesis()
                    .push()

                player.sendMessage(
                    plugin.langYml.getMessage("offline-keys-received")
                        .replace(oldValue = "%amount%", newValue = toGet.toString())
                        .replace(oldValue = "%crate%", newValue = key.displayName)
                )
            }
        }
    }
}
