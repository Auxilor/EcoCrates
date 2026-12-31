package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.api.event.CrateOpenEvent
import wiki.ecohub.ecocrates.api.event.CrateRewardEvent
import wiki.ecohub.ecocrates.api.event.PickInfo
import wiki.ecohub.ecocrates.rewards.service.PendingRewards
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardResolver
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.Player
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.TriggerData

/** Fires a crate's open and reward events, runs its effects and gives its rewards. */
class CrateRewarding(
    private val pendingRewards: PendingRewards,
    private val resolver: RewardResolver
) {
    /**
     * Fires the [CrateOpenEvent] for one pick of a fresh open.
     *
     * @return The event's reward, or null if the event was cancelled.
     */
    fun fireOpenEvent(crate: Crate, player: Player, method: OpenMethod, reward: Reward, pick: PickInfo): Reward? =
        fire(CrateOpenEvent(player, crate, method.type, reward, false, pick), reward)

    /**
     * Fires the [CrateOpenEvent] for a reroll of one pick.
     *
     * @return The event's reward, or null if the event was cancelled.
     */
    fun fireRerollEvent(crate: Crate, player: Player, method: OpenMethod, reward: Reward, pick: PickInfo): Reward? =
        fire(CrateOpenEvent(player, crate, method.type, reward, true, pick), reward)

    private fun fire(event: CrateOpenEvent, reward: Reward): Reward? {
        Bukkit.getPluginManager().callEvent(event)
        return event.takeUnless { it.isCancelled }?.let { resolver.resolve(reward = it.reward, fallback = reward) }
    }

    fun triggerOpenEffects(crate: Crate, player: Player, location: Location) {
        crate.definition.effects.open?.trigger(
            TriggerData(player = player, location = location)
                .dispatch(player.toDispatcher())
                .apply { addPlaceholders(crateValues(crate)) }
        )
    }

    fun triggerFinishEffects(
        crate: Crate,
        player: Player,
        reward: Reward,
        pickValues: List<NamedValue>,
        location: Location?
    ) {
        crate.definition.effects.finish?.trigger(
            TriggerData(player = player, location = location)
                .dispatch(player.toDispatcher())
                .apply {
                    addPlaceholders(
                        crateValues(crate) + listOf(
                            NamedValue(identifier = "reward", value = reward.name),
                            NamedValue(identifier = "reward_id", value = reward.id)
                        ) + pickValues
                    )
                }
        )
    }

    /** Runs the all-finish effects once for every reward of an open. */
    fun runAllFinishEffects(crate: Crate, player: Player, rewards: List<Reward>, location: Location? = null) {
        crate.definition.effects.allFinish?.trigger(
            TriggerData(player = player, location = location)
                .dispatch(player.toDispatcher())
                .apply {
                    addPlaceholders(
                        crateValues(crate) + listOf(
                            NamedValue(identifier = "rewards", value = rewards.joinToString(", ") { it.name }),
                            NamedValue(identifier = "reward_amount", value = rewards.size)
                        )
                    )
                }
        )
    }

    /**
     * Gives one pick of an open (or queues it if [player] is offline), firing [CrateRewardEvent]
     * and running finish effects. The pick's reward is replaced by the one event listeners left.
     */
    fun deliver(crate: Crate, player: Player, delivery: PickDelivery) {
        val pick = delivery.pick

        if (!player.isOnline) {
            pendingRewards.queue(player, crate, pick.reward)
            return
        }

        val event = CrateRewardEvent(player, crate, pick.reward, PickInfo(pick.number, pick.isBonus))
        Bukkit.getPluginManager().callEvent(event)
        val reward = resolver.resolve(reward = event.reward, fallback = pick.reward)
        pick.reward = reward

        val placeholders = pickValues(pickNumber = pick.number, amount = delivery.amount)

        if (delivery.runFinishEffects) {
            triggerFinishEffects(crate, player, reward, placeholders, delivery.location)
        }

        crate.definition.stats.recordWin(player, reward.id)
        reward.giveTo(
            player = player,
            sourceName = crate.name,
            sourceId = crate.id,
            extraPlaceholders = placeholders
        )
    }

    fun pickValues(pickNumber: Int, amount: Int): List<NamedValue> = listOf(
        NamedValue(identifier = "reward_number", value = pickNumber),
        NamedValue(identifier = "reward_amount", value = amount)
    )

    private fun crateValues(crate: Crate): List<NamedValue> = listOf(
        NamedValue(identifier = "crate", value = crate.name),
        NamedValue(identifier = "crate_id", value = crate.id)
    )
}
