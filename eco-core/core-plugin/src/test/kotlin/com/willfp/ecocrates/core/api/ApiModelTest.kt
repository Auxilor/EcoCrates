package com.willfp.ecocrates.core.api

import com.willfp.ecocrates.api.crate.CratesManager
import com.willfp.ecocrates.api.crate.OpenMethodType
import com.willfp.ecocrates.api.envoy.EnvoysManager
import com.willfp.ecocrates.api.event.CrateOpenEvent
import com.willfp.ecocrates.api.event.PickInfo
import com.willfp.ecocrates.api.event.RewardWeightEvent
import com.willfp.ecocrates.api.key.KeysManager
import com.willfp.ecocrates.api.placed.PlacedCratesManager
import com.willfp.ecocrates.api.pouch.PouchesManager
import com.willfp.ecocrates.api.reward.RewardsManager
import com.willfp.ecocrates.crates.service.OpenMethod
import io.mockk.mockk
import org.bukkit.entity.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ApiModelTest {
    @Test
    fun `open method maps both ways`() {
        for (type in OpenMethodType.entries) {
            assertEquals(expected = type, actual = OpenMethod.forType(type).type)
            assertEquals(expected = type.id, actual = OpenMethod.forType(type).id)
        }
    }

    @Test
    fun `services expose managers`() {
        val crates = mockk<CratesManager>()
        val keys = mockk<KeysManager>()
        val rewards = mockk<RewardsManager>()
        val pouches = mockk<PouchesManager>()
        val envoys = mockk<EnvoysManager>()
        val placed = mockk<PlacedCratesManager>()
        val services = EcoCratesServices(crates, keys, rewards, pouches, envoys, placed)
        assertSame(expected = crates, actual = services.crates)
        assertSame(expected = keys, actual = services.keys)
        assertSame(expected = rewards, actual = services.rewards)
        assertSame(expected = pouches, actual = services.pouches)
        assertSame(expected = envoys, actual = services.envoys)
        assertSame(expected = placed, actual = services.placedCrates)
    }

    @Test
    fun `open event can be cancelled`() {
        val event = CrateOpenEvent(mockk<Player>(), mockk(), OpenMethodType.MONEY, mockk(), false, PickInfo(2, true))
        event.isCancelled = true
        assertTrue(event.isCancelled)
        assertEquals(expected = 2, actual = event.pickNumber)
        assertTrue(event.isBonus)
    }

    @Test
    fun `weight event is writable`() {
        val event = RewardWeightEvent(mockk<Player>(), mockk(), 2.0)
        event.weight *= 3
        assertEquals(expected = 6.0, actual = event.weight)
    }
}
