package wiki.ecohub.ecocrates.crates.service

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.ServerProfile
import wiki.ecohub.game.entity.player.profile
import java.util.UUID

/** A crate's stored counts: each player's opens, and the server's last winner and reward. */
class CrateStats(
    val opensKey: PersistentDataKey<Int>,
    private val lastWinnerKey: PersistentDataKey<String>,
    private val lastRewardKey: PersistentDataKey<String>
) {
    fun getOpens(player: OfflinePlayer): Int = player.profile.read(opensKey)

    /** Counts one open for [player]. Rerolls count as opens too. */
    fun recordOpen(player: Player) {
        player.profile.write(opensKey, getOpens(player) + 1)
    }

    fun recordWin(player: Player, rewardId: String) {
        ServerProfile.load().apply {
            write(lastWinnerKey, player.uniqueId.toString())
            write(lastRewardKey, rewardId)
        }
    }

    fun lastWinner(): OfflinePlayer? = ServerProfile.load().read(lastWinnerKey)
        .takeIf { it.isNotBlank() }
        ?.let { Bukkit.getOfflinePlayer(UUID.fromString(it)) }

    fun lastRewardId(): String? = ServerProfile.load().read(lastRewardKey)
}
