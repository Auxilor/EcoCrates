package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.commands.envoy.envoyEndCommand
import wiki.ecohub.ecocrates.commands.envoy.envoyLocateCommand
import wiki.ecohub.ecocrates.commands.envoy.envoySetCommand
import wiki.ecohub.ecocrates.commands.envoy.envoyStartCommand
import wiki.ecohub.ecocrates.commands.envoy.envoyUnsetCommand
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/** `/ecocrates envoy` subcommand; groups the set/unset/locate/start/end envoy admin commands. */
internal fun CommandBuilder<CommandSender>.envoyCommand(services: CommandServices) = subcommand(
    name = "envoy",
    permission = "ecocrates.command.envoy"
) {
    envoySubcommands(services)
}

internal fun CommandBuilder<CommandSender>.envoySubcommands(services: CommandServices) {
    envoySetCommand(services)
    envoyUnsetCommand(services)
    envoyLocateCommand(services)
    envoyStartCommand(services)
    envoyEndCommand(services)
}
