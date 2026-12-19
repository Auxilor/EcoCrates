package wiki.ecohub.ecocrates.rewards.integration

import wiki.ecohub.ecocrates.core.placeholders.PlaceholderSource
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.getTotalWins
import wiki.ecohub.ecocrates.rewards.service.getWins
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecocrates_<reward>_wins%` and `%ecocrates_<reward>_total%` for every loaded reward. */
class RewardPlaceholders(private val rewards: () -> Collection<Reward>) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = rewards().flatMap { reward ->
        listOf(
            PlayerPlaceholder(plugin, "${reward.id}_wins") { reward.getWins(it).toString() },
            PlayerlessPlaceholder(plugin, "${reward.id}_total") { reward.getTotalWins().toString() }
        )
    }
}
