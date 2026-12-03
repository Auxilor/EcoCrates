package com.willfp.ecocrates.commands

import com.willfp.ecocrates.converters.Converters
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.convertCommand() = subcommand(
    name = "convert",
    permission = "ecocrates.command.convert"
) {
    executes {
        val converter = argument(0, "must-specify-converter", "invalid-converter") { Converters.get(it) }

        reply("converting")
        converter.convert()
        reply("converted")
    }

    completes {
        if (args.size == 1) Converters.values().map { it.id } else emptyList()
    }
}
