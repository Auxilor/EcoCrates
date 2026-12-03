package com.willfp.ecocrates.commands

import com.willfp.ecocrates.crate.Crates
import com.willfp.ecocrates.crate.OpenMethod
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

private const val OTHERS_PERMISSION = "ecocrates.command.open.others"

internal fun CommandBuilder<CommandSender>.openCommand() = playerSubcommand(
    name = "open",
    permission = "ecocrates.command.open"
) {
    executes {
        val crate = argument(0, "must-specify-crate", "invalid-crate") { Crates.getByID(it) }
        val target = if (args.size >= 2 && sender.hasPermission(OTHERS_PERMISSION)) player(1) else sender

        if (target != sender && !crate.hasVirtualKey(target)) {
            reply("player-not-enough-keys", "player" to target.name, "crate" to crate.name)
        }

        target.runOwned(plugin) { crate.openWithMethod(target, OpenMethod.VIRTUAL_KEY) }
    }

    completes {
        when {
            args.size == 1 -> Crates.values().map { it.id }
            args.size == 2 && sender.hasPermission(OTHERS_PERMISSION) -> playerNames()
            else -> emptyList()
        }
    }
}
