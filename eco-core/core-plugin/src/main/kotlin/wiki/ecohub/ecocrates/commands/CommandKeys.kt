package wiki.ecohub.ecocrates.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.keysCommand(services: CommandServices) = playerSubcommand(
    name = "keys",
    permission = "ecocrates.command.keys"
) {
    executes {
        services.keyMenu.open(sender)
    }
}
