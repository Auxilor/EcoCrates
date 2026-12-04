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

    override fun roll() {
        // No roll.
    }

    override fun tick(tick: Int) {
        // No tick.
    }

    override fun shouldContinueTicking(tick: Int): Boolean {
        return false
    }

    override fun onFinish() {
        // No finish.
    }

    object Factory : RollFactory<RollInstant>("instant") {
        override val isGuiRoll = true

        override val maxRewards = Int.MAX_VALUE

        override fun create(options: RollOptions): RollInstant = RollInstant(options)
    }
}
