package wiki.ecohub.ecocrates.effectssystem.effects

import org.bukkit.event.EventHandler
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.arguments
import wiki.ecohub.ecocrates.api.event.RewardWeightEvent
import wiki.ecohub.ecocrates.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect

class EffectRewardWeightMultiplier(
    private val rewards: ConfigDrivenRegistry<Reward>
) : MultiMultiplierEffect<Reward>("reward_weight_multiplier") {
    override val description = "Multiplies the weight of one or all EcoCrates rewards while the holder is active."

    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The reward weight multiplier. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "rewards",
            description = "List of reward names to apply the multiplier to. If omitted, applies to all rewards.",
            type = ArgType.STRING_LIST
        )
    }

    override val key = "rewards"

    override fun getElement(key: String): Reward? = rewards.find(key)

    override fun getAllElements(): Collection<Reward> = rewards.all()

    @EventHandler(ignoreCancelled = true)
    fun handle(event: RewardWeightEvent) {
        val reward = rewards.find(event.reward.id) ?: return
        event.weight *= getMultiplier(event.player.toDispatcher(), reward)
    }
}
