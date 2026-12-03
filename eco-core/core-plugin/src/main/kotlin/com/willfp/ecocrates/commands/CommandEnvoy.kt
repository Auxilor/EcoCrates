package com.willfp.ecocrates.commands

import com.willfp.ecocrates.commands.envoy.envoyEndCommand
import com.willfp.ecocrates.commands.envoy.envoyLocateCommand
import com.willfp.ecocrates.commands.envoy.envoySetCommand
import com.willfp.ecocrates.commands.envoy.envoyStartCommand
import com.willfp.ecocrates.commands.envoy.envoyUnsetCommand
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/** `/ecocrates envoy` subcommand; groups the set/unset/locate/start/end envoy admin commands. */
internal fun CommandBuilder<CommandSender>.envoyCommand() = subcommand(
    name = "envoy",
    permission = "ecocrates.command.envoy"
) {
    envoySubcommands()
}

internal fun CommandBuilder<CommandSender>.envoySubcommands() {
    envoySetCommand()
    envoyUnsetCommand()
    envoyLocateCommand()
    envoyStartCommand()
    envoyEndCommand()
}
