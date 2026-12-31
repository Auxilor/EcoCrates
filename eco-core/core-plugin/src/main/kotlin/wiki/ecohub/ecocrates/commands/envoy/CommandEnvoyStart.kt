package wiki.ecohub.ecocrates.commands.envoy

import wiki.ecohub.ecocrates.commands.CommandServices
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/** `/ecocrates envoy start <category>` - manually starts an envoy session for the given category. */
internal fun CommandBuilder<CommandSender>.envoyStartCommand(services: CommandServices) = subcommand(
    name = "start",
    permission = "ecocrates.command.envoy.start"
) {
    executes {
        val category = argument(
            index = 0,
            missingKey = "must-specify-envoy",
            invalidKey = "invalid-envoy"
        ) { services.envoys.find(it) }

        if (services.envoySessions.isActive()) {
            fail("envoy-already-active")
        }

        services.envoySessions.start(category) { started ->
            if (started) {
                sender.sendMessage(
                    services.plugin.langYml.getMessage("envoy-started")
                        .withEnvoyPlaceholders(category)
                        .replace(oldValue = "%amount%", newValue = services.envoySessions.remaining().toString())
                )
            } else {
                reply("envoy-start-failed")
            }
        }
    }

    completes {
        if (args.size <= 1) services.envoys.all().map { it.id } else emptyList()
    }
}
