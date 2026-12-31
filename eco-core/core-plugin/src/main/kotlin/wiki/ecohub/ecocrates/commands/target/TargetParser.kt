package wiki.ecohub.ecocrates.commands.target

/** What a give/take/preview command acts on, as typed in the type slot. */
enum class TargetType(
    val token: String,
    val variants: List<String>,
    val variantRequired: Boolean,
    val defaultVariant: String?
) {
    KEY("key", listOf("physical", "virtual"), false, "virtual"),
    ENVOY("envoy", listOf("flare", "compass"), true, null),
    POUCH("pouch", emptyList(), false, null),
    CRATE("crate", emptyList(), false, null);

    companion object {
        fun fromToken(raw: String?): TargetType? =
            raw?.let { token -> entries.firstOrNull { it.token.equals(token, ignoreCase = true) } }
    }
}

/** Which pre-typed syntax, if any, a command still accepts. */
enum class LegacySyntax {
    /** `<crate> [physical|virtual|flare|compass] [amount]` */
    GIVE,

    /** `<crate>` */
    PREVIEW,

    NONE
}

/**
 * A parsed command target. `keyViaCrate` is true for legacy key commands, where `id` is a crate ID
 * whose shared key must be looked up.
 */
data class ParsedTarget(
    val type: TargetType,
    val id: String,
    val variant: String?,
    val amount: Int,
    val isLegacy: Boolean,
    val keyViaCrate: Boolean
)

enum class TargetParseError {
    MISSING_TYPE,
    INVALID_TYPE,
    MISSING_ID,
    MISSING_VARIANT,
    INVALID_VARIANT,
    INVALID_AMOUNT
}

sealed interface TargetParseResult {
    data class Success(val target: ParsedTarget) : TargetParseResult

    /** [type] is set when the error concerns a known type, e.g. which variants it accepts. */
    data class Failure(val error: TargetParseError, val type: TargetType? = null) : TargetParseResult
}

/**
 * Parses the `<type> <id> [variant] [amount]` part of a command, falling back
 * to the old untyped syntax when the first argument isn't a type token.
 * Doesn't check that IDs exist - that's up to the caller.
 *
 * `parseAmount`: 1 if the amount is absent, the parsed value if it's a valid amount (>= 1),
 * or null if it's present but invalid.
 */
object TargetParser {
    private const val AMOUNT_AFTER_VARIANT_INDEX = 3

    private val legacyEnvoyVariants = TargetType.ENVOY.variants

    /**
     * Optional variant omitted: whatever follows the ID is the amount.
     */
    fun parse(args: List<String>, allowed: Set<TargetType>, legacy: LegacySyntax): TargetParseResult {
        val first = args.firstOrNull()
        val type = first?.let { TargetType.fromToken(it) }

        return when {
            first == null -> TargetParseResult.Failure(TargetParseError.MISSING_TYPE)
            type == null -> parseLegacy(first, args, legacy)
            type !in allowed -> TargetParseResult.Failure(TargetParseError.INVALID_TYPE, type)
            else -> parseTyped(type, args)
        }
    }

    private fun parseLegacy(first: String, args: List<String>, legacy: LegacySyntax): TargetParseResult =
        when (legacy) {
            LegacySyntax.GIVE -> parseLegacyGive(args)
            LegacySyntax.PREVIEW -> TargetParseResult.Success(
                ParsedTarget(TargetType.CRATE, first, null, 1, isLegacy = true, keyViaCrate = false)
            )
            LegacySyntax.NONE -> TargetParseResult.Failure(TargetParseError.INVALID_TYPE)
        }

    private fun parseTyped(type: TargetType, args: List<String>): TargetParseResult {
        val id = args.getOrNull(1)
        val rawVariant = args.getOrNull(2)
        val variant = type.variants.firstOrNull { it.equals(rawVariant, ignoreCase = true) }
        val rawAmountAfterVariant = args.getOrNull(AMOUNT_AFTER_VARIANT_INDEX)
        val missingVariant = if (rawVariant == null) {
            TargetParseError.MISSING_VARIANT
        } else {
            TargetParseError.INVALID_VARIANT
        }

        return when {
            id == null -> TargetParseResult.Failure(TargetParseError.MISSING_ID, type)
            type.variants.isEmpty() -> withAmount(rawVariant, type) { typed(type, id, null, it) }
            variant != null -> withAmount(rawAmountAfterVariant, type) { typed(type, id, variant, it) }
            type.variantRequired -> TargetParseResult.Failure(missingVariant, type)
            else -> withAmount(rawVariant, type) { typed(type, id, type.defaultVariant, it) }
        }
    }

    private fun typed(type: TargetType, id: String, variant: String?, amount: Int) =
        ParsedTarget(type, id, variant, amount, isLegacy = false, keyViaCrate = false)

    private fun parseLegacyGive(args: List<String>): TargetParseResult {
        val id = args[0]
        val rawVariant = args.getOrNull(1)
        val rawAmount = args.getOrNull(2)
        val envoyVariant = legacyEnvoyVariants.firstOrNull { it.equals(rawVariant, ignoreCase = true) }
        val keyVariant = if (rawVariant.equals("physical", ignoreCase = true)) "physical" else "virtual"

        return if (envoyVariant != null) {
            withAmount(rawAmount, TargetType.ENVOY) { amount ->
                ParsedTarget(TargetType.ENVOY, id, envoyVariant, amount, isLegacy = true, keyViaCrate = false)
            }
        } else {
            withAmount(rawAmount, TargetType.KEY) { amount ->
                ParsedTarget(TargetType.KEY, id, keyVariant, amount, isLegacy = true, keyViaCrate = true)
            }
        }
    }

    private fun withAmount(raw: String?, type: TargetType, build: (Int) -> ParsedTarget): TargetParseResult {
        val amount = parseAmount(raw)

        return if (amount == null) {
            TargetParseResult.Failure(TargetParseError.INVALID_AMOUNT, type)
        } else {
            TargetParseResult.Success(build(amount))
        }
    }

    private fun parseAmount(raw: String?): Int? =
        if (raw == null) 1 else raw.toIntOrNull()?.takeIf { it >= 1 }

    /** The new-syntax command equivalent to [target], for deprecation messages. */
    fun format(subcommand: String, playerArg: String?, target: ParsedTarget, includeAmount: Boolean): String =
        listOfNotNull(
            "/ecocrates",
            subcommand,
            playerArg,
            target.type.token,
            target.id,
            target.variant,
            if (includeAmount) target.amount.toString() else null
        ).joinToString(" ")
}
