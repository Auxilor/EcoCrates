package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.commands.target.GiveTargets
import wiki.ecohub.ecocrates.commands.target.LegacySyntax
import wiki.ecohub.ecocrates.commands.target.ResolvedTarget
import wiki.ecohub.ecocrates.commands.target.giveParsed
import wiki.ecohub.ecocrates.commands.target.nameOf
import wiki.ecohub.ecocrates.commands.target.queueParsed
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.findKnownPlayer
import wiki.ecohub.game.entity.runOwned

/**
 * `/ecocrates give <player> <key|envoy|pouch> <id> [variant] [amount]`.
 * The old `give <player> <crate> [physical|virtual|flare|compass] [amount]`
 * still works, with a deprecation notice.
 *
 * Gives on the recipient's region when they're online: the console runs off the
 * player's region on Folia, and physical items go into their inventory.
 */
internal fun CommandBuilder<CommandSender>.giveCommand(services: CommandServices) = subcommand(
    name = "give",
    permission = "ecocrates.command.give"
) {
    executes {
        val playerName = argument(index = 0, missingKey = "must-specify-player")
        val parsed = services.targets.parse(this, args.drop(1), GiveTargets.giveTypes, LegacySyntax.GIVE)
        val request = GiveRequest(sender, playerName, services.targets.resolveGive(this, parsed))
        val player = findKnownPlayer(playerName) ?: fail("invalid-player")
        val online = player.player

        if (online != null) {
            online.runOwned(services.plugin) { services.give(request, player) }
        } else {
            services.give(request, player)
        }
    }

    completes {
        if (args.size <= 1) {
            playerNames()
        } else {
            services.targets.tabComplete(args.drop(1), GiveTargets.giveTypes, includeAmounts = true)
        }
    }
}

private class GiveRequest(
    val sender: CommandSender,
    val playerName: String,
    val resolved: ResolvedTarget
)

private fun CommandServices.give(request: GiveRequest, player: OfflinePlayer) {
    val (target, parsed) = request.resolved

    if (!target.giveParsed(player, parsed)) {
        if (player.isOnline) {
            request.sender.sendMessage(plugin.langYml.getMessage("invalid-player"))
            return
        }

        target.queueParsed(player, parsed)
    }

    request.sender.sendMessage(
        plugin.langYml.getMessage("gave-item")
            .replace(oldValue = "%amount%", newValue = parsed.amount.toString())
            .replace(oldValue = "%item%", newValue = target.nameOf(parsed))
            .replace(oldValue = "%user%", newValue = PlayerUtils.getSavedDisplayName(player))
    )

    targets.warnIfLegacy(
        sender = request.sender,
        subcommand = "give",
        playerArg = request.playerName,
        target = parsed,
        includeAmount = true
    )
}
