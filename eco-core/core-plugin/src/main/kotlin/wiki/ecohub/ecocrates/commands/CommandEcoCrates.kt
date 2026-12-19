package wiki.ecohub.ecocrates.commands

import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.modules.leaderboards.command.TopListing
import wiki.ecohub.modules.leaderboards.command.topSubcommand

/** Root `/ecocrates` command; dispatches to all crate-related subcommands. */
internal fun ecoCratesCommand(services: CommandServices): EcoCommand =
    services.plugin.command(name = "ecocrates", permission = "ecocrates.command.ecocrates") {
        openCommand(services)
        previewCommand(services)
        giveCommand(services)
        keysCommand(services)
        setCommand(services)
        forceOpenCommand(services)
        resetWinsCommand(services)
        resetTotalWinsCommand(services)
        convertCommand(services)
        giveAllCommand(services)
        takeCommand(services)
        giveOfflineCommand(services)
        sendCommand(services)
        reloadSubcommand(
            "ecocrates.command.reload",
            "crates" to { services.crates.all().size },
            "keys" to { services.keys.all().size },
            "rewards" to { services.rewards.all().size }
        ) {
            services.reloadAnimations()
        }
        topSubcommand(
            permission = "ecocrates.command.top",
            invalidKey = "invalid-crate",
            ids = { services.crates.all().map { it.id } },
            listing = { id ->
                services.crates.find(id)?.let { crate ->
                    TopListing(crate.leaderboard, mapOf("crate" to crate.name)) { entry ->
                        mapOf("opens" to entry.value.toInt().toString())
                    }
                }
            },
            invalidPageKey = "invalid-page",
            enabled = { services.plugin.configYml.getBool("leaderboard.enabled") }
        )
        envoyCommand(services)
    }
