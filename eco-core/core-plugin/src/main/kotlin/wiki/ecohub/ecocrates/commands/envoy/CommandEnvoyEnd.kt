package wiki.ecohub.ecocrates.commands.envoy

import wiki.ecohub.ecocrates.commands.CommandServices
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/**
 * `/ecocrates envoy end` - force-ends the currently active envoy session, if any.
 *
 * The category is captured before end(), which clears the active session.
 */
internal fun CommandBuilder<CommandSender>.envoyEndCommand(services: CommandServices) = subcommand(
    name = "end",
    permission = "ecocrates.command.envoy.end"
) {
    executes {
        val session = services.envoySessions.active ?: fail("envoy-not-active")

        val category = session.category
        services.envoySessions.end()

        sender.sendMessage(services.plugin.langYml.getMessage("envoy-ended").withEnvoyPlaceholders(category))
    }
}
