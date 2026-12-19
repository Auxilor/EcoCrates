package wiki.ecohub.ecocrates.core.api

import wiki.ecohub.ecocrates.pouches.service.Pouch
import wiki.ecohub.ecocrates.pouches.service.PouchCatalogue
import wiki.ecohub.ecocrates.pouches.service.PouchItemTag
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class PouchCatalogueTest {
    private val pouch = mockk<Pouch>(relaxed = true) { every { id } returns "loot" }
    private val itemTag = mockk<PouchItemTag>()
    private val catalogue = PouchCatalogue({ listOf(pouch) }, { id -> pouch.takeIf { id == "loot" } }, itemTag)
    private val player = mockk<Player>(relaxed = true)

    @Test
    fun `lists and finds pouches`() {
        assertEquals(expected = listOf(pouch), actual = catalogue.getPouches().toList())
        assertSame(expected = pouch, actual = catalogue.getPouch("loot"))
    }

    @Test
    fun `gives queues and takes`() {
        val offline = mockk<OfflinePlayer>()
        every { pouch.item.take(player, 2) } returns true
        catalogue.give(player, pouch, 3)
        catalogue.queue(offline, pouch, 1)
        assertTrue(catalogue.take(player, pouch, 2))
        verify { pouch.item.give(player, 3) }
        verify { pouch.item.adjustToGet(offline, 1) }
    }

    @Test
    fun `reads opens`() {
        val offline = mockk<OfflinePlayer>()
        every { pouch.getOpens(offline) } returns 7
        assertEquals(expected = 7, actual = catalogue.getOpens(offline, pouch))
    }

    @Test
    fun `opens the held pouch`() {
        val held = mockk<ItemStack>()
        every { player.inventory.itemInMainHand } returns held
        every { itemTag.read(held) } returns "loot"
        catalogue.openHeld(player)
        verify { pouch.open(player, held) }
    }

    @Test
    fun `preview opens menu`() {
        catalogue.preview(player, pouch)
        verify { pouch.previewForPlayer(player) }
    }
}
