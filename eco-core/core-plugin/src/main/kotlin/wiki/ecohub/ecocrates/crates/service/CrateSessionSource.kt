package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.api.event.PickInfo
import wiki.ecohub.ecocrates.crates.service.open.OpenContext
import wiki.ecohub.ecocrates.crates.service.open.OpenPick
import wiki.ecohub.ecocrates.crates.service.open.SessionSource
import wiki.ecohub.ecocrates.crates.service.roll.Roll
import wiki.ecohub.ecocrates.crates.service.roll.RollOptions
import wiki.ecohub.ecocrates.crates.service.roll.RollPickContext
import wiki.ecohub.ecocrates.rewards.service.Reward
import org.bukkit.entity.Player
import wiki.ecohub.core.price.ConfiguredPrice

/**
 * Opens a crate through a session, with the crate's rerolls and placed crate.
 *
 * [crate] The crate being opened.
 */
class CrateSessionSource(
    private val crate: Crate,
    private val rewarding: CrateRewarding,
    private val opener: CrateOpener,
    private val state: CrateOpenState
) : SessionSource {
    private val rerollProfile: RerollProfile
        get() = crate.definition.access.rerollProfile

    override val maxRewards: Int
        get() = crate.rollFactory.maxRewards

    override fun createRoll(
        player: Player,
        context: OpenContext,
        rewards: List<Reward>,
        isReroll: Boolean,
        pickContext: RollPickContext
    ): Roll = crate.rollFactory.create(
        RollOptions(rewards, crate, player, context, isReroll, state.rollEnvironment)
            .apply { this.pickContext = pickContext }
    )

    override fun hidePlacedCrate(player: Player, context: OpenContext) {
        crate.hidePlacedCrate(player, context)
    }

    override fun showPlacedCrate(player: Player, context: OpenContext) {
        crate.showPlacedCrate(player, context)
    }

    override fun deliver(player: Player, pick: OpenPick, amount: Int) {
        crate.deliver(player = player, pick = pick, amount = amount)
    }

    override fun finishOpen(player: Player, rewards: List<Reward>) {
        rewarding.runAllFinishEffects(crate, player, rewards)
    }

    override fun canStartReroll(player: Player): Boolean =
        !opener.hasRanOutOfRewardsAndNotify(crate, player) && !state.openingPlayers.isOpening(player)

    override fun canReroll(player: Player, pick: OpenPick): Boolean = rerollProfile.enabled
        && pick.rerolls < rerollProfile.maxRerolls
        && player.hasPermission(crate.rerollPermission)
        && rerollProfile.priceFor(pick.rerolls + 1).canAfford(player)
        && pick.reward.isRerollable
        && (!pick.isBonus || crate.multiRewardSettings.isBonusRerollable)

    override fun rerollPrice(pick: OpenPick): ConfiguredPrice = rerollProfile.priceFor(pick.rerolls + 1)

    override fun beginReroll(player: Player, method: OpenMethod, replacement: Reward, pick: PickInfo): Reward? =
        rewarding.fireRerollEvent(crate, player, method, replacement, pick)
            ?.also { crate.definition.stats.recordOpen(player) }
}
