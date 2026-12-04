package com.willfp.ecocrates.core.api

import com.willfp.ecocrates.api.envoy.EnvoyLocationType
import com.willfp.ecocrates.crates.service.Crate
import com.willfp.ecocrates.envoys.model.EnvoySchedule
import com.willfp.ecocrates.envoys.model.SpawnLocationMode
import com.willfp.ecocrates.envoys.service.EnvoyCategory
import com.willfp.ecocrates.envoys.service.EnvoyEffects
import com.willfp.ecocrates.envoys.service.EnvoyExtras
import com.willfp.ecocrates.envoys.service.EnvoyRarity
import com.willfp.ecocrates.envoys.service.EnvoySpawning
import com.willfp.ecocrates.envoys.service.RarityDrop
import com.willfp.ecocrates.pouches.service.Pouch
import com.willfp.ecocrates.rewards.service.Reward
import io.mockk.every
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import com.willfp.ecocrates.api.crate.Crate as CrateApi
import com.willfp.ecocrates.api.envoy.EnvoyCategory as EnvoyCategoryApi
import com.willfp.ecocrates.api.pouch.Pouch as PouchApi
import com.willfp.ecocrates.api.reward.Reward as RewardApi

class ApiPropertiesTest {
    private val gem = mockk<Reward> { every { id } returns "gem" }

    @Test
    fun `crate exposes roll and bonus`() {
        val crate = Crate(
            id = "common",
            name = "Common",
            definition = mockk(relaxed = true),
            preview = { mockk(relaxed = true) },
            services = mockk()
        )
        val api: CrateApi = crate
        every { crate.definition.rewards.rollFactory.id } returns "csgo"
        every { crate.definition.rewards.bonusChances.expressions } returns listOf("50")
        assertEquals(expected = "csgo", actual = api.rollId)
        assertEquals(expected = listOf("50"), actual = api.bonusChanceExpressions)
    }

    @Test
    fun `pouch exposes item and roll`() {
        val item = mockk<ItemStack>()
        val pouch = Pouch(
            id = "loot",
            name = "Loot",
            definition = mockk(relaxed = true),
            preview = { mockk(relaxed = true) },
            services = mockk()
        )
        val api: PouchApi = pouch
        every { pouch.definition.rewards.rollFactory.id } returns "instant"
        every { pouch.definition.access.permission.name } returns "ecocrates.pouch.loot"
        every { pouch.definition.item.item } returns item
        assertEquals(expected = "instant", actual = api.rollId)
        assertEquals(expected = "ecocrates.pouch.loot", actual = api.permissionNode)
        assertSame(expected = item, actual = api.pouchItem)
    }

    @Test
    fun `envoy exposes spawns`() {
        val rarity = EnvoyRarity(
            categoryId = "storm",
            categoryName = "Storm",
            id = "rare",
            drop = RarityDrop("Rare", 1.0, 0, listOf(gem), null),
            look = mockk()
        )
        val category: EnvoyCategoryApi = EnvoyCategory(
            id = "storm",
            name = "Storm",
            spawning = EnvoySpawning(
                duration = 600,
                schedule = EnvoySchedule(listOf("12:00"), 0),
                locationMode = SpawnLocationMode.POINTS,
                radiusBox = null,
                minSpawns = 1,
                maxSpawns = 3
            ),
            rarities = listOf(rarity),
            extras = EnvoyExtras(null, null, null, null),
            effects = EnvoyEffects(null, null)
        )
        assertEquals(expected = EnvoyLocationType.POINTS, actual = category.spawns.locationType)
        assertEquals(expected = listOf("12:00"), actual = category.spawns.startTimes)
        assertFalse(category.hasFlare)
        assertFalse(category.hasCompass)
        assertEquals(expected = listOf("gem"), actual = category.rarities.single().rewardIds)
    }

    @Test
    fun `reward exposes display item`() {
        val item = mockk<ItemStack>()
        val reward: RewardApi = Reward(
            id = "gem",
            name = "Gem",
            definition = mockk { every { display.baseItem.clone() } returns item },
            services = mockk()
        )
        assertSame(expected = item, actual = reward.displayItem)
    }
}
