package com.willfp.ecocrates.commands

import com.willfp.ecocrates.commands.target.GiveTargets
import com.willfp.ecocrates.commands.target.LegacySyntax
import com.willfp.ecocrates.commands.target.TargetCommands
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.runOwned

/**
 * `/ecocrates take <player> <type> <id> [variant] [amount]`. All-or-nothing:
 * takes nothing if the player doesn't have enough.
 */
internal fun CommandBuilder<CommandSender>.takeCommand() = subcommand(
    name = "take",
    permission = "ecocrates.command.take"
) {
    executes {
        val player = player(0)
        val parsed = TargetCommands.parse(sender, args.drop(1), GiveTargets.giveTypes, LegacySyntax.GIVE)
            ?: return@executes
        val (target, resolved) = TargetCommands.resolveGive(sender, parsed) ?: return@executes

        player.runOwned(plugin) {
            val taken = target.take(player, resolved.id, resolved.variant, resolved.amount)

            reply(
                if (taken) "took-item" else "not-enough-took-item",
                "amount" to resolved.amount,
                "item" to target.displayName(resolved.id, resolved.variant),
                "user" to PlayerUtils.getSavedDisplayName(player)
            )

            TargetCommands.warnIfLegacy(sender, "take", args[0], resolved, includeAmount = true)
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
