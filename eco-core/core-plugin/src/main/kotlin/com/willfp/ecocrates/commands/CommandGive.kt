package com.willfp.ecocrates.commands

import com.willfp.ecocrates.commands.target.GiveTarget
import com.willfp.ecocrates.commands.target.GiveTargets
import com.willfp.ecocrates.commands.target.LegacySyntax
import com.willfp.ecocrates.commands.target.ParsedTarget
import com.willfp.ecocrates.commands.target.TargetCommands
import com.willfp.ecocrates.plugin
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
 */
internal fun CommandBuilder<CommandSender>.giveCommand() = subcommand(
    name = "give",
    permission = "ecocrates.command.give"
) {
    executes {
        val playerName = argument(0, "must-specify-player")
        val parsed = TargetCommands.parse(sender, args.drop(1), GiveTargets.giveTypes, LegacySyntax.GIVE)
            ?: return@executes
        val (target, resolved) = TargetCommands.resolveGive(sender, parsed) ?: return@executes
        val player = findKnownPlayer(playerName) ?: fail("invalid-player")
        val online = player.player

        if (online != null) {
            online.runOwned(plugin) { give(sender, playerName, player, target, resolved) }
        } else {
            give(sender, playerName, player, target, resolved)
        }
    }

    completes {
        if (args.size <= 1) {
            playerNames()
        } else {
            TargetCommands.tabComplete(args.drop(1), GiveTargets.giveTypes, includeAmounts = true)
        }
    }
}

/**
 * Gives on the recipient's region when they're online: the console runs off the
 * player's region on Folia, and physical items go into their inventory.
 */
private fun give(
    sender: CommandSender,
    playerName: String,
    player: OfflinePlayer,
    target: GiveTarget,
    resolved: ParsedTarget
) {
    if (!target.give(player, resolved.id, resolved.variant, resolved.amount)) {
        if (player.isOnline) {
            sender.sendMessage(plugin.langYml.getMessage("invalid-player"))
            return
        }

        target.queue(player = player, id = resolved.id, variant = resolved.variant, amount = resolved.amount)
    }

    sender.sendMessage(
        plugin.langYml.getMessage("gave-item")
            .replace("%amount%", resolved.amount.toString())
            .replace("%item%", target.displayName(resolved.id, resolved.variant))
            .replace("%user%", PlayerUtils.getSavedDisplayName(player))
    )

    TargetCommands.warnIfLegacy(sender, "give", playerName, resolved, includeAmount = true)
}
