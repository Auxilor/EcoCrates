package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.keys.service.SharedKey
import org.bukkit.ChatColor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.findKnownPlayer

private val tradeAmountCompletions = listOf("1", "2", "3", "4", "5", "10")

/**
 * `/ecocrates send <player> <key name> [amount]` - trades virtual keys to another player. The key
 * name can span several arguments, and the amount defaults to 1.
 */
internal fun CommandBuilder<CommandSender>.sendCommand(services: CommandServices) = playerSubcommand(
    name = "send",
    permission = "ecocrates.command.send"
) {
    executes {
        val playerName = argument(index = 0, missingKey = "must-specify-player")
        val (key, amount) = services.tradedKey(this)
        val recipient = findKnownPlayer(playerName)?.takeIf { it.uniqueId != sender.uniqueId }
            ?: fail("invalid-player")

        if (key.getVirtualKeys(sender) < amount) {
            reject { player ->
                player.sendMessage(
                    plugin.langYml.getMessage("key-trade-insufficient")
                        .replace(oldValue = "%key%", newValue = key.displayName)
                )
            }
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
                .replace(oldValue = "%amount%", newValue = amount.toString())
                .replace(oldValue = "%key%", newValue = key.displayName)
                .replace(oldValue = "%player%", newValue = PlayerUtils.getSavedDisplayName(sender))
        )
    }

    completes {
        if (args.size == 1) playerNames() else services.keyCompletions(args.drop(1))
    }
}

private fun CommandServices.tradedKey(context: CommandContext<Player>): Pair<SharedKey, Int> {
    if (context.args.size < 2) {
        context.fail("must-specify-key")
    }

    val keyArgs = context.args.drop(1)
    val amountArg = if (keyArgs.size > 1) keyArgs.last().toIntOrNull()?.takeIf { it > 0 } else null
    val keyName = if (amountArg != null) keyArgs.dropLast(1).joinToString(" ") else keyArgs.joinToString(" ")
    val key = keys.all().firstOrNull { it.name.equals(keyName, ignoreCase = true) } ?: context.fail("invalid-key")

    if (!key.isTradeable) {
        context.fail("key-not-tradeable")
    }

    return key to (amountArg ?: 1)
}

private fun CommandServices.keyCompletions(keyArgs: List<String>): List<String> {
    if (keyArgs.size > 1) {
        val namePrefix = keyArgs.dropLast(1).joinToString(" ")
        val matched = keys.all().firstOrNull { it.name.equals(namePrefix, ignoreCase = true) }
        if (matched != null && matched.isTradeable) {
            return tradeAmountCompletions
        }
    }

    val typed = keyArgs.joinToString(" ")
    val prefix = keyArgs.dropLast(1).joinToString(" ").let { if (it.isEmpty()) it else "$it " }

    return keys.all()
        .asSequence()
        .filter { it.isTradeable }
        .mapNotNull { ChatColor.stripColor(it.displayName) }
        .filter { it.startsWith(typed, ignoreCase = true) }
        .map { it.substring(prefix.length) }
        .toList()
}
