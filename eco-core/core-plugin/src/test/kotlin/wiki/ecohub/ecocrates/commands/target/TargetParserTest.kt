package wiki.ecohub.ecocrates.commands.target

import wiki.ecohub.ecocrates.commands.target.TargetParseResult.Failure
import wiki.ecohub.ecocrates.commands.target.TargetParseResult.Success
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class TargetParserTest {
    private val giveTypes = setOf(TargetType.KEY, TargetType.ENVOY, TargetType.POUCH)
    private val previewTypes = setOf(TargetType.CRATE, TargetType.POUCH)

    private fun give(vararg args: String) = TargetParser.parse(args.toList(), giveTypes, LegacySyntax.GIVE)
    private fun preview(vararg args: String) = TargetParser.parse(args.toList(), previewTypes, LegacySyntax.PREVIEW)
    private fun success(result: TargetParseResult) = assertIs<Success>(result).target
    private fun err(result: TargetParseResult) = assertIs<Failure>(result).error

    @Test
    fun `key with variant and amount`() {
        assertEquals(
            expected = ParsedTarget(
                type = TargetType.KEY,
                id = "demo_key",
                variant = "physical",
                amount = 5,
                isLegacy = false,
                keyViaCrate = false
            ),
            actual = success(give("key", "demo_key", "physical", "5"))
        )
    }

    @Test
    fun `key defaults to virtual`() {
        assertEquals(
            expected = ParsedTarget(
                type = TargetType.KEY,
                id = "demo_key",
                variant = "virtual",
                amount = 3,
                isLegacy = false,
                keyViaCrate = false
            ),
            actual = success(give("key", "demo_key", "3"))
        )
    }

    @Test
    fun `type token case insensitive`() {
        val target = success(give("KEY", "demo_key", "Physical"))
        assertEquals(expected = TargetType.KEY, actual = target.type)
        assertEquals(expected = "physical", actual = target.variant)
        assertEquals(expected = 1, actual = target.amount)
    }

    @Test
    fun `envoy requires a variant`() {
        assertEquals(expected = TargetParseError.MISSING_VARIANT, actual = err(give("envoy", "airdrop")))
        assertEquals(expected = TargetParseError.INVALID_VARIANT, actual = err(give("envoy", "airdrop", "physical")))
        assertEquals(expected = "compass", actual = success(give("envoy", "airdrop", "compass", "2")).variant)
    }

    @Test
    fun `pouch takes no variant`() {
        assertEquals(
            expected = ParsedTarget(TargetType.POUCH, "mining", null, 4, isLegacy = false, keyViaCrate = false),
            actual = success(give("pouch", "mining", "4"))
        )
    }

    @Test
    fun `missing amount defaults to one`() {
        assertEquals(expected = 1, actual = success(give("pouch", "mining")).amount)
    }

    @Test
    fun `invalid amount is reported`() {
        assertEquals(expected = TargetParseError.INVALID_AMOUNT, actual = err(give("pouch", "mining", "lots")))
        assertEquals(expected = TargetParseError.INVALID_AMOUNT, actual = err(give("pouch", "mining", "-3")))
        assertEquals(expected = TargetParseError.INVALID_AMOUNT, actual = err(give("pouch", "mining", "0")))
    }

    @Test
    fun `legacy give bad amount`() {
        assertEquals(expected = TargetParseError.INVALID_AMOUNT, actual = err(give("demo_crate", "virtual", "-1")))
        assertEquals(expected = TargetParseError.INVALID_AMOUNT, actual = err(give("airdrop", "flare", "0")))
    }

    @Test
    fun `variant slot bad amount`() {
        assertEquals(expected = TargetParseError.INVALID_AMOUNT, actual = err(give("key", "demo_key", "physcal")))
    }

    @Test
    fun `missing pieces are reported`() {
        assertEquals(expected = TargetParseError.MISSING_TYPE, actual = err(give()))
        assertEquals(expected = TargetParseError.MISSING_ID, actual = err(give("pouch")))
    }

    @Test
    fun `type not allowed here`() {
        assertEquals(expected = TargetParseError.INVALID_TYPE, actual = err(give("crate", "demo")))
        assertEquals(expected = TargetParseError.INVALID_TYPE, actual = err(preview("key", "demo_key")))
    }

    @Test
    fun `legacy give defaults virtual`() {
        assertEquals(
            expected = ParsedTarget(
                type = TargetType.KEY,
                id = "demo_crate",
                variant = "virtual",
                amount = 1,
                isLegacy = true,
                keyViaCrate = true
            ),
            actual = success(give("demo_crate"))
        )
    }

    @Test
    fun `legacy physical with amount`() {
        assertEquals(
            expected = ParsedTarget(
                type = TargetType.KEY,
                id = "demo_crate",
                variant = "physical",
                amount = 5,
                isLegacy = true,
                keyViaCrate = true
            ),
            actual = success(give("demo_crate", "physical", "5"))
        )
    }

    @Test
    fun `legacy give envoy item`() {
        assertEquals(
            expected = ParsedTarget(
                type = TargetType.ENVOY,
                id = "airdrop",
                variant = "flare",
                amount = 2,
                isLegacy = true,
                keyViaCrate = false
            ),
            actual = success(give("airdrop", "flare", "2"))
        )
    }

    @Test
    fun `legacy preview is a crate`() {
        assertEquals(
            expected = ParsedTarget(TargetType.CRATE, "demo_crate", null, 1, isLegacy = true, keyViaCrate = false),
            actual = success(preview("demo_crate"))
        )
    }

    @Test
    fun `no legacy, unknown token fails`() {
        assertEquals(
            expected = TargetParseError.INVALID_TYPE,
            actual = err(TargetParser.parse(listOf("demo_crate"), giveTypes, LegacySyntax.NONE))
        )
    }

    @Test
    fun `type-named id is new syntax`() {
        assertEquals(expected = TargetParseError.MISSING_ID, actual = err(preview("crate")))
    }

    @Test
    fun `format builds new command`() {
        val target = ParsedTarget(
            type = TargetType.KEY,
            id = "demo_key",
            variant = "physical",
            amount = 5,
            isLegacy = true,
            keyViaCrate = false
        )
        assertEquals(
            expected = "/ecocrates give Steve key demo_key physical 5",
            actual = TargetParser.format(
                subcommand = "give",
                playerArg = "Steve",
                target = target,
                includeAmount = true
            )
        )

        val pouch = ParsedTarget(TargetType.POUCH, "mining", null, 1, isLegacy = false, keyViaCrate = false)
        assertEquals(
            expected = "/ecocrates giveall pouch mining 1",
            actual = TargetParser.format("giveall", null, pouch, true)
        )
        assertEquals(
            expected = "/ecocrates preview pouch mining",
            actual = TargetParser.format("preview", null, pouch, false)
        )
    }
}
