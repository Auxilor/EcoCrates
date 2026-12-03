package com.willfp.ecocrates.commands

import com.willfp.ecocrates.crate.Keys
import com.willfp.ecocrates.plugin
import org.bukkit.ChatColor
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.findKnownPlayer

private val tradeAmountCompletions = listOf("1", "2", "3", "4", "5", "10")

/**
 * `/ecocrates send <player> <key name> [amount]` - trades virtual keys to another player. The key
 * name can span several arguments.
 */
internal fun CommandBuilder<CommandSender>.sendCommand() = playerSubcommand(
    name = "send",
    permission = "ecocrates.command.send"
) {
    executes {
        val playerName = argument(0, "must-specify-player")

        if (args.size < 2) {
            fail("must-specify-key")
        }

        val keyArgs = args.drop(1)
        val amountArg = if (keyArgs.size > 1) keyArgs.last().toIntOrNull()?.takeIf { it > 0 } else null
        val keyName = if (amountArg != null) keyArgs.dropLast(1).joinToString(" ") else keyArgs.joinToString(" ")
        val amount = amountArg ?: 1

        val key = Keys.values().firstOrNull { it.name.equals(keyName, ignoreCase = true) } ?: fail("invalid-key")

        if (!key.isTradeable) {
            fail("key-not-tradeable")
        }

        val recipient = findKnownPlayer(playerName)?.takeIf { it.uniqueId != sender.uniqueId }
            ?: fail("invalid-player")

        if (key.getVirtualKeys(sender) < amount) {
            reply("key-trade-insufficient", "key" to key.displayName)
            return@executes
        }

        key.adjustVirtualKeys(sender, -amount)
        key.adjustVirtualKeys(recipient, amount)

        reply(
            "key-trade-sent",
            "amount" to amount,
            "key" to key.displayName,
            "player" to PlayerUtils.getSavedDisplayName(recipient)
        )

        recipient.player?.sendMessage(
            plugin.langYml.getMessage("key-trade-received")
                .replace("%amount%", amount.toString())
                .replace("%key%", key.displayName)
                .replace("%player%", PlayerUtils.getSavedDisplayName(sender))
        )
    }

    completes {
        if (args.size == 1) playerNames() else keyCompletions(args.drop(1))
    }
}

/**
 * Completions for a key name that can span several arguments, or for the amount once [keyArgs]
 * before the last already name a tradeable key.
 */
private fun keyCompletions(keyArgs: List<String>): List<String> {
    if (keyArgs.size > 1) {
        val namePrefix = keyArgs.dropLast(1).joinToString(" ")
        val matched = Keys.values().firstOrNull { it.name.equals(namePrefix, ignoreCase = true) }
        if (matched != null && matched.isTradeable) {
            return tradeAmountCompletions
        }
    }

    val typed = keyArgs.joinToString(" ")
    val prefix = keyArgs.dropLast(1).joinToString(" ").let { if (it.isEmpty()) it else "$it " }

    return Keys.values()
        .filter { it.isTradeable }
        .mapNotNull { ChatColor.stripColor(it.displayName) }
        .filter { it.startsWith(typed, ignoreCase = true) }
        .map { it.substring(prefix.length) }
}
