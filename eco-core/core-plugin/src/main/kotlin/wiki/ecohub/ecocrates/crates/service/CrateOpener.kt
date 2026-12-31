package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.api.event.PickInfo
import wiki.ecohub.ecocrates.crates.service.open.OpenContext
import wiki.ecohub.ecocrates.crates.service.open.OpenPick
import wiki.ecohub.ecocrates.crates.service.open.OpenSession
import wiki.ecohub.ecocrates.crates.service.open.planPicks
import wiki.ecohub.ecocrates.rewards.service.Reward
import org.bukkit.Location
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Opens crates: checks the method, permission and open conditions, takes the key or payment, and
 * starts the open session that plays the rolls. Failing open conditions run their own not-met effects.
 */
class CrateOpener(
    private val plugin: EcoPlugin,
    private val rewarding: CrateRewarding,
    private val state: CrateOpenState
) {
    fun openWithMethod(crate: Crate, player: Player, method: OpenMethod, target: OpenTarget) {
        val canOpen = canOpenAndNotify(crate, player, method)
            && hasPermissionAndNotify(crate, player)
            && meetsOpenConditions(crate, player, target.location)

        if (canOpen && open(crate, player, method, target)) {
            method.useMethod(crate, player)
        }
    }

    /**
     * Opens every key [player] can pay for via [method] in one go, running open and finish effects
     * either once for the whole batch or per key. Stops once [player] has run out of rewards,
     * leaving the remaining keys unspent.
     */
    fun openAllWithMethod(crate: Crate, player: Player, method: OpenMethod, location: Location?) {
        if (
            !canOpenAndNotify(crate, player, method)
            || !hasPermissionAndNotify(crate, player)
            || !meetsOpenConditions(crate, player, location)
        ) {
            return
        }

        val openLocation = location ?: player.eyeLocation
        var remainingOpens = method.getBulkAmount(crate, player)
        var lastPicks: List<OpenPick>? = null
        val batchRewards = ArrayList<Reward>()

        while (remainingOpens-- > 0 && !hasRanOutOfRewardsAndNotify(crate, player)) {
            val picks = openOneKeyOfAll(crate, player, method, openLocation, isFirstKey = lastPicks == null)

            if (picks.isNotEmpty()) {
                lastPicks = picks
                batchRewards += picks.map { it.reward }
            }
        }

        if (!crate.definition.placement.isOpenAllEffectsPerKey) {
            lastPicks?.let { picks ->
                val last = picks.last()
                rewarding.triggerFinishEffects(
                    crate,
                    player,
                    last.reward,
                    rewarding.pickValues(pickNumber = last.number, amount = picks.size),
                    openLocation
                )
                rewarding.runAllFinishEffects(crate, player, batchRewards, openLocation)
            }
        }
    }

    /**
     * Starts an open for [player], who is assumed to have paid: decides every pick, then plays them
     * through rolls, offering rerolls, and gives each reward as it is accepted.
     */
    fun open(crate: Crate, player: Player, method: OpenMethod, target: OpenTarget): Boolean {
        if (hasRanOutOfRewardsAndNotify(crate, player) || isBusy(player)) {
            return false
        }

        val openLocation = target.location ?: player.eyeLocation
        val picks = planPicks(crate, player, method)

        if (picks.isNotEmpty()) {
            rewarding.triggerOpenEffects(crate, player, openLocation)
            crate.definition.stats.recordOpen(player)

            state.sessions.start(
                OpenSession(
                    crate,
                    player,
                    picks,
                    OpenContext(method, openLocation, target.placedCrate),
                    CrateSessionSource(crate, rewarding, this, state),
                    state.openServices
                )
            )
        }

        return picks.isNotEmpty()
    }

    /** If [player] has a roll playing or an open in progress. */
    fun isBusy(player: Player): Boolean =
        state.openingPlayers.isOpening(player) || state.sessions.get(player) != null

    fun hasRanOutOfRewardsAndNotify(crate: Crate, player: Player): Boolean {
        val ranOut = crate.hasRanOutOfRewards(player)

        if (ranOut) {
            player.sendMessage(plugin.langYml.getMessage("all-rewards-used"))
        }

        return ranOut
    }

    private fun openOneKeyOfAll(
        crate: Crate,
        player: Player,
        method: OpenMethod,
        location: Location,
        isFirstKey: Boolean
    ): List<OpenPick> {
        val picks = planPicks(crate, player, method)
        val perKey = crate.definition.placement.isOpenAllEffectsPerKey

        if (picks.isNotEmpty()) {
            method.useMethod(crate, player)
            crate.definition.stats.recordOpen(player)

            if (perKey || isFirstKey) {
                rewarding.triggerOpenEffects(crate, player, location)
            }

            for (pick in picks) {
                rewarding.deliver(crate, player, PickDelivery(pick, picks.size, location, runFinishEffects = perKey))
            }

            if (perKey) {
                rewarding.runAllFinishEffects(crate, player, picks.map { it.reward }, location)
            }
        }

        return picks
    }

    private fun planPicks(crate: Crate, player: Player, method: OpenMethod): List<OpenPick> =
        crate.planPicks(player) { pickNumber, reward, isBonus ->
            rewarding.fireOpenEvent(crate, player, method, reward, PickInfo(pickNumber, isBonus))
        }

    fun canOpenAndNotify(crate: Crate, player: Player, method: OpenMethod): Boolean =
        if (!crate.canPayToOpen && method == OpenMethod.MONEY) {
            canOpenAndNotify(crate, player, OpenMethod.VIRTUAL_KEY)
        } else {
            method.canUseAndNotify(crate, player)
        }

    private fun hasPermissionAndNotify(crate: Crate, player: Player): Boolean {
        val hasPermission = player.hasPermission(crate.permission)

        if (!hasPermission) {
            crate.notify(player, "no-crate-permission")
        }

        return hasPermission
    }

    fun meetsOpenConditions(crate: Crate, player: Player, location: Location?): Boolean =
        crate.definition.effects.openConditions.areMetAndTrigger(
            TriggerData(player = player, location = location ?: player.location)
                .dispatch(player.toDispatcher())
        )
}
