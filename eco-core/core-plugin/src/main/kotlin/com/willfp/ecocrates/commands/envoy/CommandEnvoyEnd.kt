package com.willfp.ecocrates.commands.envoy

import com.willfp.ecocrates.envoy.session.EnvoySessions
import com.willfp.ecocrates.envoy.withEnvoyPlaceholders
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/** `/ecocrates envoy end` - force-ends the currently active envoy session, if any. */
internal fun CommandBuilder<CommandSender>.envoyEndCommand() = subcommand(
    name = "end",
    permission = "ecocrates.command.envoy.end"
) {
    executes {
        val session = EnvoySessions.active ?: fail("envoy-not-active")

        // Captured before end(), which clears the active session.
        val category = session.category
        EnvoySessions.end()

        sender.sendMessage(plugin.langYml.getMessage("envoy-ended").withEnvoyPlaceholders(category))
    }
}
