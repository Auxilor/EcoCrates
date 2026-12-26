package wiki.ecohub.ecocrates.commands.envoy

import wiki.ecohub.ecocrates.commands.CommandServices
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/** `/ecocrates envoy unset <category> <number>` - removes a previously set envoy spawn point. */
internal fun CommandBuilder<CommandSender>.envoyUnsetCommand(services: CommandServices) = subcommand(
    name = "unset",
    permission = "ecocrates.command.envoy.set"
) {
    executes {
        val category = argument(
            index = 0,
            missingKey = "must-specify-envoy",
            invalidKey = "invalid-envoy"
        ) { services.envoys.find(it) }
        val number = args.getOrNull(1)?.toIntOrNull() ?: fail("must-specify-point")

        if (!services.envoyPoints.remove(category.id, number)) {
            fail("envoy-point-not-found")
        }

        sender.sendMessage(
            services.plugin.langYml.getMessage("envoy-point-unset")
                .replace(oldValue = "%number%", newValue = number.toString())
                .withEnvoyPlaceholders(category)
        )
    }

    completes {
        when (args.size) {
            1 -> services.envoys.all().map { it.id }
            2 -> services.envoys.find(args[0])
                ?.let { category -> services.envoyPoints.get(category.id).keys.map { it.toString() } }
                .orEmpty()
            else -> emptyList()
        }
    }
}
