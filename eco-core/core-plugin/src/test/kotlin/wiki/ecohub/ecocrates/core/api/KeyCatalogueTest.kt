package wiki.ecohub.ecocrates.core.api

import wiki.ecohub.ecocrates.keys.service.KeyCatalogue
import wiki.ecohub.ecocrates.keys.service.SharedKey
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class KeyCatalogueTest {
    private val key = mockk<SharedKey>(relaxed = true) { every { id } returns "vote" }
    private val opened = CopyOnWriteArrayList<Player>()
    private val catalogue = KeyCatalogue({ listOf(key) }, { id -> key.takeIf { id == "vote" } }, opened::add)
    private val from = mockk<OfflinePlayer>()
    private val to = mockk<OfflinePlayer>()

    @Test
    fun `lists and finds keys`() {
        assertEquals(expected = listOf(key), actual = catalogue.getKeys().toList())
        assertSame(expected = key, actual = catalogue.getKey("vote"))
    }

    @Test
    fun `reads and adjusts balance`() {
        every { key.getVirtualKeys(from) } returns 3
        assertEquals(expected = 3, actual = catalogue.getVirtualKeys(from, key))
        catalogue.adjustVirtualKeys(from, key, 2)
        verify { key.adjustVirtualKeys(from, 2) }
    }

    @Test
    fun `creates owned items`() {
        val item = mockk<ItemStack>()
        every { key.createItem(from) } returns item
        assertSame(expected = item, actual = catalogue.createItem(key, from))
    }

    @Test
    fun `sends tradeable keys`() {
        every { key.isTradeable } returns true
        every { key.getVirtualKeys(from) } returns 5
        assertTrue(catalogue.send(from, to, key, 2))
        verify { key.adjustVirtualKeys(from, -2) }
        verify { key.adjustVirtualKeys(to, 2) }
    }

    @Test
    fun `refuses short balance`() {
        every { key.isTradeable } returns true
        every { key.getVirtualKeys(from) } returns 1
        assertFalse(catalogue.send(from, to, key, 2))
    }

    @Test
    fun `reads and queues owed keys`() {
        every { key.getKeysToGet(from) } returns 2
        assertEquals(expected = 2, actual = catalogue.getKeysToGet(from, key))
        catalogue.queuePhysicalKeys(from, key, 3)
        verify { key.queueKeys(from, 3) }
    }

    @Test
    fun `opens the key menu`() {
        val player = mockk<Player>()
        catalogue.openKeyMenu(player)
        assertEquals(expected = listOf(player), actual = opened)
    }
}
