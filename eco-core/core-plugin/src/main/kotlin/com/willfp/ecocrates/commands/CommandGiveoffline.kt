package com.willfp.ecocrates.commands

import com.willfp.ecocrates.commands.target.GiveTarget
import com.willfp.ecocrates.commands.target.GiveTargets
import com.willfp.ecocrates.commands.target.LegacySyntax
import com.willfp.ecocrates.commands.target.ParsedTarget
import com.willfp.ecocrates.commands.target.TargetCommands
import com.willfp.ecocrates.plugin
import com.willfp.ecocrates.util.CrateKeyListener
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
 */
internal fun CommandBuilder<CommandSender>.giveOfflineCommand() = subcommand(
    name = "giveoffline",
    permission = "ecocrates.command.giveoffline"
) {
    executes {
        val parsed = TargetCommands.parse(sender, args, GiveTargets.giveTypes, LegacySyntax.GIVE) ?: return@executes
        val (target, resolved) = TargetCommands.resolveGive(sender, parsed) ?: return@executes

        val givenOnline = Bukkit.getOnlinePlayers().map { online ->
            // Inventory work has to happen on the player's region.
            plugin.scheduler.on(online)
                .onRetired { target.queue(online, resolved.id, resolved.variant, resolved.amount) }
                .run {
                    if (!target.give(online, resolved.id, resolved.variant, resolved.amount)) {
                        target.queue(online, resolved.id, resolved.variant, resolved.amount)
                    }
                }
            online.uniqueId
        }.toSet()

        forEachSavedPlayer(plugin) { offline ->
            if (offline.uniqueId !in givenOnline) {
                queueAndHandToLateJoiner(offline, target, resolved)
            }
        }.exceptionally { error ->
            plugin.logger.log(Level.WARNING, "Failed giving to offline players", error)
            null
        }

        reply(
            "gave-item-offline",
            "amount" to resolved.amount,
            "item" to target.displayName(resolved.id, resolved.variant)
        )

        TargetCommands.warnIfLegacy(sender, "giveoffline", null, resolved, includeAmount = true)
    }

    completes {
        TargetCommands.tabComplete(args, GiveTargets.giveTypes, includeAmounts = true)
    }
}

private fun queueAndHandToLateJoiner(offline: OfflinePlayer, target: GiveTarget, resolved: ParsedTarget) {
    target.queue(offline, resolved.id, resolved.variant, resolved.amount)

    Bukkit.getPlayer(offline.uniqueId)?.let { joined ->
        plugin.scheduler.on(joined).run {
            if (joined.isOnline) {
                CrateKeyListener.grantPending(joined)
            }
        }
    }
}
