package com.willfp.ecocrates.commands.envoy

import com.willfp.ecocrates.envoy.Envoys
import com.willfp.ecocrates.envoy.session.EnvoySessions
import com.willfp.ecocrates.envoy.withEnvoyPlaceholders
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/** `/ecocrates envoy start <category>` - manually starts an envoy session for the given category. */
internal fun CommandBuilder<CommandSender>.envoyStartCommand() = subcommand(
    name = "start",
    permission = "ecocrates.command.envoy.start"
) {
    executes {
        val category = argument(0, "must-specify-envoy", "invalid-envoy") { Envoys[it] }

        if (EnvoySessions.isActive()) {
            fail("envoy-already-active")
        }

        EnvoySessions.start(category) { started ->
            if (!started) {
                reply("envoy-start-failed")
                return@start
            }

            sender.sendMessage(
                plugin.langYml.getMessage("envoy-started")
                    .withEnvoyPlaceholders(category)
                    .replace("%amount%", EnvoySessions.remaining().toString())
            )
        }
    }

    completes {
        if (args.size <= 1) Envoys.values().map { it.id } else emptyList()
    }
}
