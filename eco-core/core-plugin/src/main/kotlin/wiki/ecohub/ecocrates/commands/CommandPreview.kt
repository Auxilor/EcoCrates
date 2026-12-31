package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.commands.target.LegacySyntax
import wiki.ecohub.ecocrates.commands.target.TargetType
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

private val previewTypes = setOf(TargetType.CRATE, TargetType.POUCH)

/** `/ecocrates preview <crate|pouch> <id>`. The old `preview <crate>` still works. */
internal fun CommandBuilder<CommandSender>.previewCommand(services: CommandServices) = playerSubcommand(
    name = "preview",
    permission = "ecocrates.command.preview"
) {
    executes {
        val target = services.targets.parse(this, args, previewTypes, LegacySyntax.PREVIEW)

        if (target.type == TargetType.CRATE || target.type == TargetType.POUCH) {
            if (target.type == TargetType.CRATE) {
                services.crates.find(target.id)?.previewForPlayer(sender) ?: fail("invalid-crate")
            } else {
                services.pouches.find(target.id)?.previewForPlayer(sender) ?: fail("invalid-pouch")
            }

            services.targets.warnIfLegacy(
                sender = sender,
                subcommand = "preview",
                playerArg = null,
                target = target,
                includeAmount = false
            )
        }
    }

    completes {
        services.targets.tabComplete(args, previewTypes, includeAmounts = false)
    }
}
