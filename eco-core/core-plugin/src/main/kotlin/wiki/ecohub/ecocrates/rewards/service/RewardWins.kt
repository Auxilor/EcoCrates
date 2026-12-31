package wiki.ecohub.ecocrates.rewards.service

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.data.profile.ServerProfile
import wiki.ecohub.game.entity.player.profile

private const val PERCENT = 100

/** The chance, as a percentage, of [player] winning this reward among [among]. */
fun Reward.getPercentageChance(player: Player, among: Collection<Reward>): Double {
    val totalWeight = among.sumOf { it.getEffectiveWeight(player) }
    return if (totalWeight <= 0.0) 0.0 else getEffectiveWeight(player) / totalWeight * PERCENT
}

fun Reward.getWins(player: OfflinePlayer): Int =
    if (maxWins > 0) player.profile.read(definition.stats.winsKey) else 0

fun Reward.resetWins(player: OfflinePlayer) {
    if (maxWins > 0) {
        player.profile.write(definition.stats.winsKey, 0)
    }
}

fun Reward.getTotalWins(): Int = ServerProfile.load().read(definition.stats.totalWinsKey)

fun Reward.resetTotalWins() {
    ServerProfile.load().write(definition.stats.totalWinsKey, 0)
}
