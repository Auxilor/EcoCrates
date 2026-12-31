package wiki.ecohub.ecocrates.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.setCommand(services: CommandServices) = playerSubcommand(
    name = "set",
    permission = "ecocrates.command.set"
) {
    executes {
        val crate = argument(
            index = 0,
            missingKey = "must-specify-crate",
            invalidKey = "invalid-crate"
        ) { services.crates.find(it) }
        val block = sender.getTargetBlockExact(10) ?: fail("must-target-block")

        services.placedCrates.removeCrate(block.location)
        services.placedCrates.setAsCrate(block.location, crate)

        reply("set-block-as-crate")
    }

    completes {
        if (args.size == 1) services.crates.all().map { it.id } else emptyList()
    }
}
