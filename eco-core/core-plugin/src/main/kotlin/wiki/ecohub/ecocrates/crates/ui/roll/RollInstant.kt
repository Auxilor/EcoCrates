package wiki.ecohub.ecocrates.crates.ui.roll

import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.roll.Roll
import wiki.ecohub.ecocrates.crates.service.roll.RollOptions
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import org.bukkit.Location
import org.bukkit.entity.Player

class RollInstant(
    options: RollOptions
) : Roll {
    override val rewards: List<Reward> = options.rewards
    override val source: RewardSource = options.source
    override val player: Player = options.player
    override val location: Location = options.location
    override val method: OpenMethod = options.method

    override val reward: Reward = rewards.first()

    override fun roll() = Unit

    override fun tick(tick: Int) = Unit

    override fun shouldContinueTicking(tick: Int): Boolean = false

    override fun onFinish() = Unit
}
