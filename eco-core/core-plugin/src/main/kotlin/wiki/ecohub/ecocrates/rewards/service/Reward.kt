package wiki.ecohub.ecocrates.rewards.service

import wiki.ecohub.ecocrates.api.event.RewardWeightEvent
import wiki.ecohub.ecocrates.rewards.ui.BonusPlaceholders
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.data.profile.ServerProfile
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.formatEco
import java.util.Objects
import wiki.ecohub.ecocrates.api.reward.Reward as RewardApi

/**
 * A configured reward: its display item and lore, weight, win cap, and the win effects run when
 * a player receives it.
 *
 * [id] is the reward's config-file ID and [name] its formatted name.
 */
class Reward(
    override val id: String,
    override val name: String,
    internal val definition: RewardDefinition,
    private val services: RewardServices
) : KRegistrable, RewardApi {
    override val displayName: String
        get() = definition.display.displayName

    override val maxWins: Int
        get() = definition.limits.maxWins

    override val maxPerOpen: Int
        get() = definition.limits.maxPerOpen

    override val isBonusEligible: Boolean
        get() = definition.limits.isBonusEligible

    override val isRerollable: Boolean
        get() = definition.limits.isRerollable

    /** The display item with no player-specific lore. */
    fun getDisplay(): ItemStack = definition.display.baseItem.clone()

    override val displayItem: ItemStack
        get() = getDisplay()

    /** The display item for [player], with chance, weight and bonus placeholders filled in for [source]. */
    fun getDisplay(player: Player, source: RewardSource): ItemStack {
        val fastItem = FastItemStack.wrap(getDisplay())
        val weights = services.displayWeights.get(player, source)
        val rewardWeight = weights.find { it.reward == this } ?: getRewardWeight(player)
        val chance = weights.sumOf { it.effectiveWeight }.let { totalWeight ->
            if (totalWeight <= 0.0) 0.0 else rewardWeight.effectiveWeight / totalWeight * 100
        }

        val lore = definition.display.lore.map { line ->
            BonusPlaceholders.replace(
                line.replace(oldValue = "%chance%", newValue = services.chanceFormat.format(chance))
                    .replace(oldValue = "%weight%", newValue = rewardWeight.weight.toNiceString()),
                source,
                player,
                services.chanceFormat::format
            ).formatEco(player, formatPlaceholders = true)
        }

        if (definition.display.keepsLore) {
            fastItem.setLore(fastItem.getLore() + lore)
        } else {
            fastItem.setLore(lore)
        }

        return fastItem.unwrap()
    }

    /**
     * If [player] can win this reward from [source]: it has a weight above 0, or no reward does
     * and the roll falls back to every reward.
     */
    fun isObtainable(player: Player, source: RewardSource): Boolean {
        val drawableWeights = services.displayWeights.get(player, source).filter { it.weight > 0 }
        val rewardWeight = drawableWeights.find { it.reward == this } ?: return false
        return rewardWeight.effectiveWeight > 0 || drawableWeights.none { it.effectiveWeight > 0 }
    }

    /** The weight for [player] before permission multipliers: 0 once won out or without permission. */
    fun getWeight(player: Player): Double {
        val weight = definition.weighting.weight(player)
        val isWonOut = maxWins > 0 && player.profile.read(definition.stats.winsKey) >= maxWins

        return if (isWonOut || !player.hasPermission(definition.weighting.permission)) {
            0.0
        } else {
            val event = RewardWeightEvent(player, this, weight)
            Bukkit.getPluginManager().callEvent(event)
            event.weight
        }
    }

    fun getEffectiveWeight(player: Player): Double =
        applyPermissionMultiplier(player, getWeight(player))

    fun getRewardWeight(player: Player): RewardWeight {
        val weight = getWeight(player)
        return RewardWeight(this, weight, applyPermissionMultiplier(player, weight))
    }

    private fun applyPermissionMultiplier(player: Player, baseWeight: Double): Double =
        if (definition.weighting.isMultiplied) {
            baseWeight * services.multipliers.multiplierFor(player)
        } else {
            baseWeight
        }

    /** Runs the win effects for [player] and counts the win. */
    fun giveTo(
        player: Player,
        sourceName: String,
        sourceId: String,
        extraPlaceholders: List<NamedValue> = emptyList()
    ) {
        definition.winEffects?.trigger(
            TriggerData(player = player)
                .dispatch(player.toDispatcher())
                .apply {
                    addPlaceholders(
                        listOf(
                            NamedValue(identifier = "reward", value = name),
                            NamedValue(identifier = "reward_id", value = id),
                            NamedValue(identifier = "crate", value = sourceName),
                            NamedValue(identifier = "crate_id", value = sourceId)
                        ) + extraPlaceholders
                    )
                }
        )

        if (maxWins > 0) {
            player.profile.write(definition.stats.winsKey, player.profile.read(definition.stats.winsKey) + 1)
        }

        ServerProfile.load().compute(definition.stats.totalWinsKey) { it + 1 }
    }

    override fun equals(other: Any?): Boolean = this === other || other is Reward && this.id == other.id

    override fun hashCode(): Int = Objects.hash(id)

    override fun getID(): String = id
}
