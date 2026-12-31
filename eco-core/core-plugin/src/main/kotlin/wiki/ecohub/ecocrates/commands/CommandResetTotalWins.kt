package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.rewards.service.resetTotalWins
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

private const val ALL_REWARDS = "all"

internal fun CommandBuilder<CommandSender>.resetTotalWinsCommand(services: CommandServices) = subcommand(
    name = "resettotalwins",
    permission = "ecocrates.command.resettotalwins"
) {
    executes {
        val rewardId = argument(index = 0, missingKey = "must-specify-reward")

        if (rewardId == ALL_REWARDS) {
            services.rewards.all().forEach { it.resetTotalWins() }
            reply("reset-total-wins", "reward" to ALL_REWARDS)
        } else {
            val reward = services.rewards.find(rewardId) ?: fail("invalid-reward")

            reward.resetTotalWins()
            reply("reset-total-wins", "reward" to reward.name)
        }
    }

    completes {
        if (args.size == 1) services.rewards.all().map { it.id } + ALL_REWARDS else emptyList()
    }
}
