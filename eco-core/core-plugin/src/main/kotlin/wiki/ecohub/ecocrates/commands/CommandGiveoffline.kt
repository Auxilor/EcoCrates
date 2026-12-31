package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.commands.target.GiveTarget
import wiki.ecohub.ecocrates.commands.target.GiveTargets
import wiki.ecohub.ecocrates.commands.target.LegacySyntax
import wiki.ecohub.ecocrates.commands.target.ParsedTarget
import wiki.ecohub.ecocrates.commands.target.giveParsed
import wiki.ecohub.ecocrates.commands.target.nameOf
import wiki.ecohub.ecocrates.commands.target.queueParsed
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.data.playerbase.forEachSavedPlayer
import java.util.logging.Level

/**
 * `/ecocrates giveoffline <type> <id> [variant] [amount]` - gives to every
 * known player. Offline players get physical items queued for when they join.
 * Walks every player with saved data off the main thread, without keeping their profiles loaded.
 *
 * Inventory work has to happen on the player's region.
 */
internal fun CommandBuilder<CommandSender>.giveOfflineCommand(services: CommandServices) = subcommand(
    name = "giveoffline",
    permission = "ecocrates.command.giveoffline"
) {
    executes {
        val parsed = services.targets.parse(this, args, GiveTargets.giveTypes, LegacySyntax.GIVE)
        val (target, resolved) = services.targets.resolveGive(this, parsed)

        val givenOnline = Bukkit.getOnlinePlayers().map { online ->
            services.plugin.scheduler.onEntity(online)
                .onRetired { target.queueParsed(online, resolved) }
                .run {
                    if (!target.giveParsed(online, resolved)) {
                        target.queueParsed(online, resolved)
                    }
                }
            online.uniqueId
        }.toSet()

        forEachSavedPlayer(services.plugin) { offline ->
            if (offline.uniqueId !in givenOnline) {
                services.queueAndHandToLateJoiner(offline, target, resolved)
            }
        }.exceptionally { error ->
            services.plugin.logger.log(Level.WARNING, "Failed giving to offline players", error)
            null
        }

        reply(
            "gave-item-offline",
            "amount" to resolved.amount,
            "item" to target.nameOf(resolved)
        )

        services.targets.warnIfLegacy(
            sender = sender,
            subcommand = "giveoffline",
            playerArg = null,
            target = resolved,
            includeAmount = true
        )
    }

    completes {
        services.targets.tabComplete(args, GiveTargets.giveTypes, includeAmounts = true)
    }
}

private fun CommandServices.queueAndHandToLateJoiner(
    offline: OfflinePlayer,
    target: GiveTarget,
    resolved: ParsedTarget
) {
    target.queueParsed(offline, resolved)

    Bukkit.getPlayer(offline.uniqueId)?.let { joined ->
        plugin.scheduler.onEntity(joined).run {
            if (joined.isOnline) {
                grantPending(joined)
            }
        }
    }
}
