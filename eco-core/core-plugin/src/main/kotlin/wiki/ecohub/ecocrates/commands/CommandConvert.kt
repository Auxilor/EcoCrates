package wiki.ecohub.ecocrates.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.convertCommand(services: CommandServices) = subcommand(
    name = "convert",
    permission = "ecocrates.command.convert"
) {
    executes {
        val converter = argument(
            index = 0,
            missingKey = "must-specify-converter",
            invalidKey = "invalid-converter"
        ) { services.converters[it] }

        reply("converting")
        converter.convert()
        reply("converted")
    }

    completes {
        if (args.size == 1) services.converters.values().map { it.id } else emptyList()
    }
}
