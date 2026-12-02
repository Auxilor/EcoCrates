package com.willfp.ecocrates.commands

import com.willfp.ecocrates.crate.Crates
import com.willfp.ecocrates.crate.OpenMethod
import com.willfp.ecocrates.plugin
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.util.StringUtil
import wiki.ecohub.game.entity.runOwned

object CommandOpen : EcoCratesSubcommand(
    "open",
    "ecocrates.command.open",
    true
) {
    override fun onExecute(sender: CommandSender, args: List<String>) {
        var player = sender as Player

        if (args.isEmpty()) {
            player.sendMessage(plugin.langYml.getMessage("must-specify-crate"))
            return
        }

        val crate = Crates.getByID(args[0])

        if (crate == null) {
            player.sendMessage(plugin.langYml.getMessage("invalid-crate"))
            return
        }

        if (args.size >= 2 && sender.hasPermission("ecocrates.command.open.others")) {
            val specificPlayer = Bukkit.getPlayer(args[1])

            if (specificPlayer == null) {
                sender.sendMessage(plugin.langYml.getMessage("invalid-player"))
                return
            }

            player = specificPlayer
        }

        val target = player

        if (target != sender && !crate.hasVirtualKey(target)) {
            sender.sendMessage(
                plugin.langYml.getMessage("player-not-enough-keys")
                    .replace(oldValue = "%player%", newValue = target.name)
                    .replace(oldValue = "%crate%", newValue = crate.name)
            )
        }

        target.runOwned(plugin) { crate.openWithMethod(target, OpenMethod.VIRTUAL_KEY) }
    }

    override fun tabComplete(sender: CommandSender, args: List<String>): List<String> {
        val completions = mutableListOf<String>()

        if (args.isEmpty()) {
            return Crates.values().map { it.id }
        }

        if (args.size == 1) {
            StringUtil.copyPartialMatches(
                args[0],
                Crates.values().map { it.id },
                completions
            )

            return completions
        }

        if (args.size == 2 && sender.hasPermission("ecocrates.command.open.others")) {
            StringUtil.copyPartialMatches(
                args[1],
                Bukkit.getOnlinePlayers().map { it.name },
                completions
            )

            return completions
        }

        return emptyList()
    }
}
