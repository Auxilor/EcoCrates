package com.willfp.ecocrates.crates.ui.roll

import com.willfp.ecocrates.crates.service.OpenMethod
import com.willfp.ecocrates.crates.service.roll.Roll
import com.willfp.ecocrates.crates.service.roll.RollFactory
import com.willfp.ecocrates.crates.service.roll.RollOptions
import com.willfp.ecocrates.rewards.service.Reward
import com.willfp.ecocrates.rewards.service.RewardSource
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
