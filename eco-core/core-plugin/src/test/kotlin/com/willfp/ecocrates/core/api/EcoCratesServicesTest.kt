package com.willfp.ecocrates.core.api

import com.willfp.ecocrates.api.crate.Crate
import com.willfp.ecocrates.crates.service.CrateCatalogue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class EcoCratesServicesTest {
    private class FakeCrate(override val id: String) : Crate {
        override val name: String = id.uppercase()
    }

    private val crates = listOf(FakeCrate("common"), FakeCrate("rare"))

    private val catalogue = CrateCatalogue({ crates }) { id -> crates.firstOrNull { it.id == id } }

    @Test
    fun `lists every crate`() = assertEquals(expected = crates, actual = catalogue.getCrates())

    @Test
    fun `finds a crate by id`() = assertEquals(expected = "RARE", actual = catalogue.getCrate("rare")?.name)

    @Test
    fun `unknown crate is null`() = assertNull(catalogue.getCrate("legendary"))

    @Test
    fun `exposes the catalogue`() = assertSame(expected = catalogue, actual = EcoCratesServices(catalogue).crates)
}
