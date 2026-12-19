package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.rewards.service.resetWins
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.data.playerbase.forEachSavedPlayerOwned
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.findKnownPlayer

private const val ALL_PLAYERS = "all"

internal fun CommandBuilder<CommandSender>.resetWinsCommand(services: CommandServices) = subcommand(
    name = "resetwins",
    permission = "ecocrates.command.resetwins"
) {
    executes {
        val playerName = argument(index = 0, missingKey = "must-specify-player")

        if (playerName == ALL_PLAYERS) {
            reply("resetting-wins", "user" to ALL_PLAYERS)

            forEachSavedPlayerOwned(
                services.plugin,
                "Failed to reset crate wins for every player",
                then = { reply("reset-wins", "user" to ALL_PLAYERS) },
                action = { resetWins(services, it) }
            )
        } else {
            val player = findKnownPlayer(playerName) ?: fail("invalid-player")

            reply("resetting-wins", "user" to PlayerUtils.getSavedDisplayName(player))
            resetWins(services, player)
            reply("reset-wins", "user" to PlayerUtils.getSavedDisplayName(player))
        }
    }

    completes {
        if (args.size == 1) playerNames() + ALL_PLAYERS else emptyList()
    }
}

private fun resetWins(services: CommandServices, player: OfflinePlayer) {
    for (crate in services.crates.all()) {
        crate.rewards.forEach { it.resetWins(player) }
    }
}
