package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.hasVirtualKey
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

private const val OTHERS_PERMISSION = "ecocrates.command.open.others"

internal fun CommandBuilder<CommandSender>.openCommand(services: CommandServices) = playerSubcommand(
    name = "open",
    permission = "ecocrates.command.open"
) {
    executes {
        val crate = argument(
            index = 0,
            missingKey = "must-specify-crate",
            invalidKey = "invalid-crate"
        ) { services.crates.find(it) }
        val target = if (args.size >= 2 && sender.hasPermission(OTHERS_PERMISSION)) player(1) else sender

        if (target != sender && !crate.hasVirtualKey(target)) {
            reply("player-not-enough-keys", "player" to target.name, "crate" to crate.name)
        }

        target.runOwned(services.plugin) { crate.openWithMethod(target, OpenMethod.VIRTUAL_KEY) }
    }

    completes {
        when {
            args.size == 1 -> services.crates.all().map { it.id }
            args.size == 2 && sender.hasPermission(OTHERS_PERMISSION) -> playerNames()
            else -> emptyList()
        }
    }
}
