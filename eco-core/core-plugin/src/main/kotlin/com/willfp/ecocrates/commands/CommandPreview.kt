package com.willfp.ecocrates.commands

import com.willfp.ecocrates.commands.target.LegacySyntax
import com.willfp.ecocrates.commands.target.TargetCommands
import com.willfp.ecocrates.commands.target.TargetType
import com.willfp.ecocrates.crate.Crates
import com.willfp.ecocrates.pouch.Pouches
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

private val previewTypes = setOf(TargetType.CRATE, TargetType.POUCH)

/** `/ecocrates preview <crate|pouch> <id>`. The old `preview <crate>` still works. */
internal fun CommandBuilder<CommandSender>.previewCommand() = playerSubcommand(
    name = "preview",
    permission = "ecocrates.command.preview"
) {
    executes {
        val target = TargetCommands.parse(sender, args, previewTypes, LegacySyntax.PREVIEW) ?: return@executes

        when (target.type) {
            TargetType.CRATE -> Crates.getByID(target.id)?.previewForPlayer(sender) ?: fail("invalid-crate")
            TargetType.POUCH -> Pouches[target.id]?.previewForPlayer(sender) ?: fail("invalid-pouch")
            else -> return@executes
        }

        TargetCommands.warnIfLegacy(sender, "preview", null, target, includeAmount = false)
    }

    completes {
        TargetCommands.tabComplete(args, previewTypes, includeAmounts = false)
    }
}
