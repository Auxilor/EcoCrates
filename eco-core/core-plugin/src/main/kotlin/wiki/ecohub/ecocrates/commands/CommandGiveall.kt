package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.commands.target.GiveTargets
import wiki.ecohub.ecocrates.commands.target.LegacySyntax
import wiki.ecohub.ecocrates.commands.target.giveParsed
import wiki.ecohub.ecocrates.commands.target.nameOf
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

/** `/ecocrates giveall <type> <id> [variant] [amount]` - gives to every online player. */
internal fun CommandBuilder<CommandSender>.giveAllCommand(services: CommandServices) = subcommand(
    name = "giveall",
    permission = "ecocrates.command.giveall"
) {
    executes {
        val parsed = services.targets.parse(this, args, GiveTargets.giveTypes, LegacySyntax.GIVE)
        val (target, resolved) = services.targets.resolveGive(this, parsed)

        for (player in Bukkit.getOnlinePlayers()) {
            player.runOwned(services.plugin) { target.giveParsed(player, resolved) }
        }

        reply(
            "gave-item-all",
            "amount" to resolved.amount,
            "item" to target.nameOf(resolved)
        )

        services.targets.warnIfLegacy(
            sender = sender,
            subcommand = "giveall",
            playerArg = null,
            target = resolved,
            includeAmount = true
        )
    }

    completes {
        services.targets.tabComplete(args, GiveTargets.giveTypes, includeAmounts = true)
    }
}
