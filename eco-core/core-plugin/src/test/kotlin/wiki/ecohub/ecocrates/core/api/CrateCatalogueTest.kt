package wiki.ecohub.ecocrates.core.api

import wiki.ecohub.ecocrates.api.crate.OpenMethodType
import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.CrateCatalogue
import wiki.ecohub.ecocrates.crates.service.CrateOpener
import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.rewards.service.Reward
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.Location
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CrateCatalogueTest {
    private val crate = mockk<Crate>(relaxed = true) { every { id } returns "common" }
    private val opener = mockk<CrateOpener>()
    private val player = mockk<Player>()
    private val catalogue = CrateCatalogue({ listOf(crate) }, { id -> crate.takeIf { id == "common" } }, opener)

    @Test
    fun `lists and finds crates`() {
        assertEquals(expected = listOf(crate), actual = catalogue.getCrates().toList())
        assertSame(expected = crate, actual = catalogue.getCrate("common"))
        assertNull(catalogue.getCrate("rare"))
    }

    @Test
    fun `open uses the method`() {
        catalogue.open(player, crate, OpenMethodType.MONEY)
        verify { crate.openWithMethod(player, OpenMethod.MONEY, null, null) }
    }

    @Test
    fun `force open skips payment`() {
        every { crate.open(player, OpenMethod.OTHER, null, null) } returns true
        assertTrue(catalogue.forceOpen(player, crate))
    }

    @Test
    fun `open all passes location`() {
        val location = mockk<Location>()
        catalogue.openAll(player, crate, OpenMethodType.VIRTUAL_KEY, location)
        verify { crate.services.opener.openAllWithMethod(crate, player, OpenMethod.VIRTUAL_KEY, location) }
    }

    @Test
    fun `preview opens menu`() {
        catalogue.preview(player, crate)
        verify { crate.previewForPlayer(player) }
    }

    @Test
    fun `reads opens and winners`() {
        val offline = mockk<OfflinePlayer>()
        val reward = mockk<Reward> { every { id } returns "diamond" }
        every { crate.definition.stats.getOpens(offline) } returns 4
        every { crate.lastWinner } returns offline
        every { crate.lastReward } returns reward
        assertEquals(expected = 4, actual = catalogue.getOpens(offline, crate))
        assertSame(expected = offline, actual = catalogue.getLastWinner(crate))
        assertEquals(expected = "diamond", actual = catalogue.getLastRewardId(crate))
    }

    @Test
    fun `opening asks the opener`() {
        every { opener.isBusy(player) } returns false
        assertFalse(catalogue.isOpening(player))
    }
}
