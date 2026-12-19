package wiki.ecohub.ecocrates.commands

import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.command

/**
 * `/ecoenvoy <sub>` is an alias for `/ecocrates envoy <sub>`, with the same subcommands.
 */
internal fun ecoEnvoyCommand(services: CommandServices): EcoCommand =
    services.plugin.command(name = "ecoenvoy", permission = "ecocrates.command.envoy") {
        envoySubcommands(services)
    }
