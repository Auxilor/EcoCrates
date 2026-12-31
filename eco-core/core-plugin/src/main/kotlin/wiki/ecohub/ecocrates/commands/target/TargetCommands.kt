package wiki.ecohub.ecocrates.commands.target

import wiki.ecohub.ecocrates.commands.CommandServices
import org.bukkit.command.CommandSender
import org.bukkit.util.StringUtil
import wiki.ecohub.core.command.CommandContext

/** A parsed target whose legacy crate ID has been swapped for its key ID, and which has been validated. */
data class ResolvedTarget(
    val target: GiveTarget,
    val parsed: ParsedTarget
)

/** Bukkit-side glue between commands and [TargetParser]: messages, validation, tab completion. */
class TargetCommands(private val services: CommandServices) {
    private val amounts = listOf("1", "2", "3", "4", "5", "10")

    /** @return The parsed target. Stops the command after telling the sender what was wrong. */
    fun parse(
        context: CommandContext<*>,
        args: List<String>,
        allowed: Set<TargetType>,
        legacy: LegacySyntax
    ): ParsedTarget =
        when (val result = TargetParser.parse(args, allowed, legacy)) {
            is TargetParseResult.Success -> result.target
            is TargetParseResult.Failure -> context.reject { it.sendMessage(errorMessage(result, allowed)) }
        }

    private fun errorMessage(failure: TargetParseResult.Failure, allowed: Set<TargetType>): String {
        val types = allowed.joinToString(", ") { it.token }

        return when (failure.error) {
            TargetParseError.MISSING_TYPE -> lang("must-specify-type").replace(oldValue = "%types%", newValue = types)
            TargetParseError.INVALID_TYPE -> lang("invalid-type").replace(oldValue = "%types%", newValue = types)
            TargetParseError.MISSING_ID -> lang("must-specify-id")
            TargetParseError.MISSING_VARIANT, TargetParseError.INVALID_VARIANT ->
                lang("invalid-variant")
                    .replace(
                        oldValue = "%variants%",
                        newValue = failure.type?.run { variants.joinToString(", ") }.orEmpty()
                    )
            TargetParseError.INVALID_AMOUNT -> lang("invalid-amount")
        }
    }

    /** @return The resolved target. Stops the command after telling the sender what was wrong. */
    fun resolveGive(context: CommandContext<*>, parsed: ParsedTarget): ResolvedTarget {
        val normalised = if (parsed.keyViaCrate) {
            val crate = services.crates.find(parsed.id) ?: context.fail("invalid-crate")
            parsed.copy(id = crate.sharedKey.id, keyViaCrate = false)
        } else {
            parsed
        }

        val target = services.giveTargets.forType(normalised.type) ?: context.reject { sender ->
            sender.sendMessage(
                lang("invalid-type")
                    .replace(
                        oldValue = "%types%",
                        newValue = GiveTargets.giveTypes.joinToString(", ") { type -> type.token }
                    )
            )
        }

        target.validationError(id = normalised.id, variant = normalised.variant)?.let { error ->
            context.reject { it.sendMessage(error) }
        }

        return ResolvedTarget(target, normalised)
    }

    fun warnIfLegacy(
        sender: CommandSender,
        subcommand: String,
        playerArg: String?,
        target: ParsedTarget,
        includeAmount: Boolean
    ) {
        if (!target.isLegacy) {
            return
        }

        sender.sendMessage(
            lang("deprecated-command-syntax")
                .replace(
                    oldValue = "%command%",
                    newValue = TargetParser.format(subcommand, playerArg, target, includeAmount)
                )
        )
    }

    private fun lang(key: String): String = services.plugin.langYml.getMessage(key)

    fun idsFor(type: TargetType): List<String> =
        services.giveTargets.forType(type)?.ids() ?: services.crates.all().map { it.id }

    private fun variantOptions(type: TargetType, amountOptions: List<String>): List<String> = when {
        type.variants.isEmpty() -> amountOptions
        type.variantRequired -> type.variants
        else -> type.variants + amountOptions
    }

    /** Completes `<type> <id> [variant] [amount]`. [args] excludes any player argument. */
    fun tabComplete(args: List<String>, allowed: Set<TargetType>, includeAmounts: Boolean): List<String> {
        if (args.isEmpty()) {
            return allowed.map { it.token }
        }

        val type = TargetType.fromToken(args[0])?.takeIf { it in allowed }
        val amountOptions = if (includeAmounts) amounts else emptyList()

        val options = when (args.size) {
            1 -> allowed.map { it.token }
            2 -> type?.let { idsFor(it) }.orEmpty()
            3 -> type?.let { variantOptions(it, amountOptions) }.orEmpty()
            4 -> if (type != null && type.variants.isNotEmpty()) amountOptions else emptyList()
            else -> emptyList()
        }

        return StringUtil.copyPartialMatches(args.last(), options, mutableListOf())
    }
}
