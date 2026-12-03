package com.willfp.ecocrates.commands

import com.willfp.ecocrates.crate.Crates
import com.willfp.ecocrates.crate.Keys
import com.willfp.ecocrates.crate.placed.crateParticleAnimations
import com.willfp.ecocrates.plugin
import com.willfp.ecocrates.reward.Rewards
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.modules.leaderboards.TopListing
import wiki.ecohub.modules.leaderboards.topSubcommand

/** Root `/ecocrates` command; dispatches to all crate-related subcommands. */
internal fun ecoCratesCommand(): EcoCommand =
    plugin.command(name = "ecocrates", permission = "ecocrates.command.ecocrates") {
        openCommand()
        previewCommand()
        giveCommand()
        keysCommand()
        setCommand()
        forceOpenCommand()
        resetWinsCommand()
        resetTotalWinsCommand()
        convertCommand()
        giveAllCommand()
        takeCommand()
        giveOfflineCommand()
        sendCommand()
        reloadSubcommand(
            "ecocrates.command.reload",
            "crates" to { Crates.values().size },
            "keys" to { Keys.values().size },
            "rewards" to { Rewards.values().size }
        ) {
            crateParticleAnimations.reload()
        }
        topSubcommand(
            permission = "ecocrates.command.top",
            invalidKey = "invalid-crate",
            ids = { Crates.values().map { it.id } },
            listing = { id ->
                Crates.getByID(id)?.let { crate ->
                    TopListing(crate.leaderboard, mapOf("crate" to crate.name)) { entry ->
                        mapOf("opens" to entry.value.toInt().toString())
                    }
                }
            },
            invalidPageKey = "invalid-page",
            enabled = { plugin.configYml.getBool("leaderboard.enabled") }
        )
        envoyCommand()
    }
