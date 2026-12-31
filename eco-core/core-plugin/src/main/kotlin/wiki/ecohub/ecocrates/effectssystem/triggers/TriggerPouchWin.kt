package wiki.ecohub.ecocrates.effectssystem.triggers

import org.bukkit.event.EventHandler
import wiki.ecohub.ecocrates.api.event.PouchRewardEvent
import wiki.ecohub.ecocrates.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.getPercentageChance
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class TriggerPouchWin(private val rewards: ConfigDrivenRegistry<Reward>) : Trigger("pouch_win") {
    override val description = "Fires when the player wins a reward from a pouch."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The percentage chance of winning this reward out of all rewards in the pouch."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    @EventHandler
    fun PouchRewardEvent.handle() {
        dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = this,
                value = rewards.find(reward.id)
                    ?.getPercentageChance(player, pouch.rewardIds.mapNotNull { rewards.find(it) })
                    ?: 0.0
            )
        )
    }
}
