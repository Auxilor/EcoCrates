package wiki.ecohub.ecocrates.commands.target

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Gives [parsed] to [player]. @return false if this needs the player online and they aren't. */
fun GiveTarget.giveParsed(player: OfflinePlayer, parsed: ParsedTarget): Boolean =
    give(player = player, id = parsed.id, variant = parsed.variant, amount = parsed.amount)

/** Gives [parsed] to [player], queueing physical items for when they join. */
fun GiveTarget.queueParsed(player: OfflinePlayer, parsed: ParsedTarget) {
    queue(player = player, id = parsed.id, variant = parsed.variant, amount = parsed.amount)
}

/** Takes [parsed] from [player], all-or-nothing. @return false if the player didn't have enough. */
fun GiveTarget.takeParsed(player: Player, parsed: ParsedTarget): Boolean =
    take(player = player, id = parsed.id, variant = parsed.variant, amount = parsed.amount)

fun GiveTarget.nameOf(parsed: ParsedTarget): String = displayName(id = parsed.id, variant = parsed.variant)
