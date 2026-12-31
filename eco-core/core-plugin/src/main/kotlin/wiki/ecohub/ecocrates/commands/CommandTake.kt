package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.commands.target.GiveTargets
import wiki.ecohub.ecocrates.commands.target.LegacySyntax
import wiki.ecohub.ecocrates.commands.target.nameOf
import wiki.ecohub.ecocrates.commands.target.takeParsed
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.runOwned

/**
 * `/ecocrates take <player> <type> <id> [variant] [amount]`. All-or-nothing:
 * takes nothing if the player doesn't have enough.
 */
internal fun CommandBuilder<CommandSender>.takeCommand(services: CommandServices) = subcommand(
    name = "take",
    permission = "ecocrates.command.take"
) {
    executes {
        val player = player(0)
        val parsed = services.targets.parse(this, args.drop(1), GiveTargets.giveTypes, LegacySyntax.GIVE)
        val (target, resolved) = services.targets.resolveGive(this, parsed)

        player.runOwned(services.plugin) {
            val taken = target.takeParsed(player, resolved)

            reply(
                if (taken) "took-item" else "not-enough-took-item",
                "amount" to resolved.amount,
                "item" to target.nameOf(resolved),
                "user" to PlayerUtils.getSavedDisplayName(player)
            )

            services.targets.warnIfLegacy(
                sender = sender,
                subcommand = "take",
                playerArg = args[0],
                target = resolved,
                includeAmount = true
            )
        }
    }

    completes {
        if (args.size <= 1) {
            playerNames()
        } else {
            services.targets.tabComplete(args.drop(1), GiveTargets.giveTypes, includeAmounts = true)
        }
    }
}
