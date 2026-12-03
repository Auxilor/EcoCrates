package com.willfp.ecocrates.commands

import com.willfp.ecocrates.crate.Crates
import com.willfp.ecocrates.crate.OpenMethod
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

private const val OTHERS_PERMISSION = "ecocrates.command.forceopen.others"

internal fun CommandBuilder<CommandSender>.forceOpenCommand() = subcommand(
    name = "forceopen",
    permission = "ecocrates.command.forceopen"
) {
    executes {
        val crate = argument(0, "must-specify-crate", "invalid-crate") { Crates.getByID(it) }
        val target = if (args.size >= 2 && sender.hasPermission(OTHERS_PERMISSION)) {
            player(1)
        } else {
            sender as? Player ?: fail("must-specify-player")
        }

        target.runOwned(plugin) { crate.open(target, OpenMethod.OTHER) }
    }

    completes {
        when {
            args.size == 1 -> Crates.values().map { it.id }
            args.size == 2 && sender.hasPermission(OTHERS_PERMISSION) -> playerNames()
            else -> emptyList()
        }
    }
}
