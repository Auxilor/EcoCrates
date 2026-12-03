package com.willfp.ecocrates.commands

import com.willfp.ecocrates.crate.Crates
import com.willfp.ecocrates.crate.placed.PlacedCrates
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.setCommand() = playerSubcommand(
    name = "set",
    permission = "ecocrates.command.set"
) {
    executes {
        val crate = argument(0, "must-specify-crate", "invalid-crate") { Crates.getByID(it) }
        val block = sender.getTargetBlockExact(10) ?: fail("must-target-block")

        PlacedCrates.removeCrate(block.location)
        PlacedCrates.setAsCrate(block.location, crate)

        reply("set-block-as-crate")
    }

    completes {
        if (args.size == 1) Crates.values().map { it.id } else emptyList()
    }
}
