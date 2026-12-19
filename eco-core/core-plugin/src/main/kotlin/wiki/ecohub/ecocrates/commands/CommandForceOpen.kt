package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.crates.service.OpenMethod
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

private const val OTHERS_PERMISSION = "ecocrates.command.forceopen.others"

internal fun CommandBuilder<CommandSender>.forceOpenCommand(services: CommandServices) = subcommand(
    name = "forceopen",
    permission = "ecocrates.command.forceopen"
) {
    executes {
        val crate = argument(
            index = 0,
            missingKey = "must-specify-crate",
            invalidKey = "invalid-crate"
        ) { services.crates.find(it) }
        val target = if (args.size >= 2 && sender.hasPermission(OTHERS_PERMISSION)) {
            player(1)
        } else {
            sender as? Player ?: fail("must-specify-player")
        }

        target.runOwned(services.plugin) { crate.open(target, OpenMethod.OTHER) }
    }

    completes {
        when {
            args.size == 1 -> services.crates.all().map { it.id }
            args.size == 2 && sender.hasPermission(OTHERS_PERMISSION) -> playerNames()
            else -> emptyList()
        }
    }
}
