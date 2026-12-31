package wiki.ecohub.ecocrates.core.api

import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardCatalogue
import wiki.ecohub.ecocrates.rewards.service.RewardResolver
import wiki.ecohub.ecocrates.rewards.service.getPercentageChance
import wiki.ecohub.ecocrates.rewards.service.getTotalWins
import wiki.ecohub.ecocrates.rewards.service.getWins
import wiki.ecohub.ecocrates.rewards.service.resetTotalWins
import wiki.ecohub.ecocrates.rewards.service.resetWins
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import wiki.ecohub.ecocrates.api.reward.Reward as RewardApi

class RewardCatalogueTest {
    private val reward = mockk<Reward>(relaxed = true) { every { id } returns "gem" }
    private val find = { id: String -> reward.takeIf { id == "gem" } }
    private val catalogue = RewardCatalogue({ listOf(reward) }, find)
    private val player = mockk<Player>()

    @Test
    fun `lists and finds rewards`() {
        assertEquals(expected = listOf(reward), actual = catalogue.getRewards().toList())
        assertSame(expected = reward, actual = catalogue.getReward("gem"))
    }

    @Test
    fun `reads weights and chance`() {
        mockkStatic(Reward::getPercentageChance)
        every { reward.getWeight(player) } returns 2.0
        every { reward.getEffectiveWeight(player) } returns 4.0
        every { reward.getPercentageChance(player, listOf(reward)) } returns 50.0
        assertEquals(expected = 2.0, actual = catalogue.getWeight(player, reward))
        assertEquals(expected = 4.0, actual = catalogue.getEffectiveWeight(player, reward))
        assertEquals(expected = 50.0, actual = catalogue.getChance(player, reward, listOf(reward)))
    }

    @Test
    fun `reads and resets wins`() {
        mockkStatic(Reward::getWins, Reward::getTotalWins, Reward::resetWins, Reward::resetTotalWins)
        val offline = mockk<OfflinePlayer>()
        every { reward.getWins(offline) } returns 1
        every { reward.getTotalWins() } returns 9
        every { reward.resetWins(offline) } just Runs
        every { reward.resetTotalWins() } just Runs
        assertEquals(expected = 1, actual = catalogue.getWins(offline, reward))
        assertEquals(expected = 9, actual = catalogue.getTotalWins(reward))
        catalogue.resetWins(offline, reward)
        catalogue.resetTotalWins(reward)
        verify { reward.resetWins(offline) }
        verify { reward.resetTotalWins() }
    }

    @Test
    fun `resolves swapped rewards`() {
        val swapped = mockk<RewardApi> { every { id } returns "gem" }
        val unknown = mockk<RewardApi> { every { id } returns "coal" }
        val fallback = mockk<Reward>()
        val resolver = RewardResolver(find)
        assertSame(expected = reward, actual = resolver.resolve(swapped, fallback))
        assertSame(expected = fallback, actual = resolver.resolve(unknown, fallback))
        assertSame(expected = reward, actual = resolver.resolve(reward, fallback))
    }
}
