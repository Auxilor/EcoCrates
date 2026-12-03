package com.willfp.ecocrates.commands

import com.willfp.ecocrates.reward.Rewards
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

private const val ALL_REWARDS = "all"

internal fun CommandBuilder<CommandSender>.resetTotalWinsCommand() = subcommand(
    name = "resettotalwins",
    permission = "ecocrates.command.resettotalwins"
) {
    executes {
        val rewardId = argument(0, "must-specify-reward")

        if (rewardId == ALL_REWARDS) {
            Rewards.values().forEach { it.resetTotalWins() }
            reply("reset-total-wins", "reward" to ALL_REWARDS)
        } else {
            val reward = Rewards.getByID(rewardId) ?: fail("invalid-reward")

            reward.resetTotalWins()
            reply("reset-total-wins", "reward" to reward.name)
        }
    }

    completes {
        if (args.size == 1) Rewards.values().map { it.id } + ALL_REWARDS else emptyList()
    }
}
