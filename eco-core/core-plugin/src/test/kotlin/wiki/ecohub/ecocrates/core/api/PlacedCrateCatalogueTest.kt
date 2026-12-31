package wiki.ecohub.ecocrates.core.api

import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrateCatalogue
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrates
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.Location
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class PlacedCrateCatalogueTest {
    private val crate = mockk<Crate> { every { id } returns "common" }
    private val placedCrates = mockk<PlacedCrates>(relaxed = true)
    private val block = mockk<Location>()
    private val location = mockk<Location>(relaxed = true).also { every { it.block.location } returns block }
    private val catalogue = PlacedCrateCatalogue(placedCrates) { id -> crate.takeIf { id == "common" } }

    @Test
    fun `reads placed crates`() {
        every { placedCrates.getCrateAt(block) } returns crate
        every { placedCrates.placed() } returns mapOf(block to crate)
        assertSame(expected = crate, actual = catalogue.getCrateAt(location))
        assertEquals(expected = mapOf(block to crate), actual = catalogue.getPlaced())
    }

    @Test
    fun `places at the block`() {
        catalogue.place(location, crate)
        verify { placedCrates.removeCrate(block) }
        verify { placedCrates.setAsCrate(block, crate) }
    }

    @Test
    fun `removes at the block`() {
        catalogue.remove(location)
        verify { placedCrates.removeCrate(block) }
    }
}
