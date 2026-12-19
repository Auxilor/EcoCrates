package wiki.ecohub.ecocrates.crates.ui.roll

import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.roll.Roll
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.crates.service.roll.RollOptions
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import org.bukkit.Location
import org.bukkit.entity.Player

class RollInstant private constructor(
    options: RollOptions
) : Roll {
    override val rewards: List<Reward> = options.rewards
    override val source: RewardSource = options.source
    override val player: Player = options.player
    override val location: Location = options.location
    override val isReroll: Boolean = options.isReroll
    override val method: OpenMethod = options.method

    override val reward: Reward = rewards.first()

    override fun roll() = Unit

    override fun tick(tick: Int) = Unit

    override fun shouldContinueTicking(tick: Int): Boolean = false

    override fun onFinish() = Unit

    object Factory : RollFactory<RollInstant>("instant") {
        override val isGuiRoll = true

        override val maxRewards = Int.MAX_VALUE

        override fun create(options: RollOptions): RollInstant = RollInstant(options)
    }
}
