package com.willfp.ecocrates.commands

import com.willfp.ecocrates.commands.target.GiveTargets
import com.willfp.ecocrates.commands.target.LegacySyntax
import com.willfp.ecocrates.commands.target.TargetCommands
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

/** `/ecocrates giveall <type> <id> [variant] [amount]` - gives to every online player. */
internal fun CommandBuilder<CommandSender>.giveAllCommand() = subcommand(
    name = "giveall",
    permission = "ecocrates.command.giveall"
) {
    executes {
        val parsed = TargetCommands.parse(sender, args, GiveTargets.giveTypes, LegacySyntax.GIVE) ?: return@executes
        val (target, resolved) = TargetCommands.resolveGive(sender, parsed) ?: return@executes

        for (player in Bukkit.getOnlinePlayers()) {
            player.runOwned(plugin) { target.give(player, resolved.id, resolved.variant, resolved.amount) }
        }

        reply(
            "gave-item-all",
            "amount" to resolved.amount,
            "item" to target.displayName(resolved.id, resolved.variant)
        )

        TargetCommands.warnIfLegacy(sender, "giveall", null, resolved, includeAmount = true)
    }

    completes {
        TargetCommands.tabComplete(args, GiveTargets.giveTypes, includeAmounts = true)
    }
}
