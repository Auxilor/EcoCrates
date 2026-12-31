package wiki.ecohub.ecocrates.core.api

import wiki.ecohub.ecocrates.api.envoy.EnvoyItemType
import wiki.ecohub.ecocrates.envoys.service.EnvoyCatalogue
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyItems
import wiki.ecohub.ecocrates.envoys.service.EnvoyPoints
import wiki.ecohub.ecocrates.envoys.service.EnvoyTools
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySession
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.Location
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class EnvoyCatalogueTest {
    private val category = mockk<EnvoyCategory> { every { id } returns "storm" }
    private val sessions = mockk<EnvoySessions>(relaxed = true)
    private val points = mockk<EnvoyPoints>(relaxed = true)
    private val items = mockk<EnvoyItems>(relaxed = true)
    private val catalogue = EnvoyCatalogue(
        { id -> category.takeIf { id == "storm" } },
        { listOf(category) },
        sessions,
        EnvoyTools(points, items)
    )

    @Test
    fun `lists and finds envoys`() {
        assertEquals(expected = listOf(category), actual = catalogue.getCategories().toList())
        assertSame(expected = category, actual = catalogue.getCategory("storm"))
    }

    @Test
    fun `reads the running envoy`() {
        val session = mockk<EnvoySession>()
        val player = mockk<OfflinePlayer>()
        every { sessions.active } returns session
        every { session.category } returns category
        every { session.collectionsFor(player) } returns 2
        every { sessions.remaining() } returns 5
        every { sessions.timers } returns mockk { every { ticksUntilStart(category) } returns 40 }
        assertSame(expected = category, actual = catalogue.getActive())
        assertEquals(expected = 5, actual = catalogue.getRemainingCrates())
        assertEquals(expected = 2, actual = catalogue.getCollected(player))
        assertEquals(expected = 40, actual = catalogue.getTicksUntilStart(category))
    }

    @Test
    fun `start refuses when active`() {
        var result: Boolean? = null
        every { sessions.isActive() } returns true
        catalogue.start(category) { result = it }
        assertEquals(expected = false, actual = result)
    }

    @Test
    fun `starts and ends sessions`() {
        val callback: (Boolean) -> Unit = {}
        every { sessions.isActive() } returns false
        catalogue.start(category, callback)
        catalogue.end()
        verify { sessions.start(category, callback) }
        verify { sessions.end() }
    }

    @Test
    fun `manages spawn points`() {
        val location = mockk<Location>()
        every { points.get("storm") } returns mapOf(1 to location)
        every { points.add("storm", location) } returns 2
        every { points.remove("storm", 1) } returns true
        assertEquals(expected = mapOf(1 to location), actual = catalogue.points.getPoints(category))
        assertEquals(expected = 2, actual = catalogue.points.addPoint(category, location))
        assertTrue(catalogue.points.removePoint(category, 1))
    }

    @Test
    fun `gives envoy items`() {
        val player = mockk<Player>()
        every { items.give(player, category, EnvoyItemType.FLARE, 1) } returns true
        every { items.give(player, category, EnvoyItemType.COMPASS, 1) } returns false
        assertTrue(catalogue.giveItem(player, category, EnvoyItemType.FLARE, 1))
        assertFalse(catalogue.giveItem(player, category, EnvoyItemType.COMPASS, 1))
    }
}
