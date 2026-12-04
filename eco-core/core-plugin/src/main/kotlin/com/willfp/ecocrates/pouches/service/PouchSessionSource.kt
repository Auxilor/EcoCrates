package com.willfp.ecocrates.pouches.service

import com.willfp.ecocrates.api.event.PickInfo
import com.willfp.ecocrates.crates.service.OpenMethod
import com.willfp.ecocrates.crates.service.open.OpenContext
import com.willfp.ecocrates.crates.service.open.OpenPick
import com.willfp.ecocrates.crates.service.open.SessionSource
import com.willfp.ecocrates.crates.service.roll.Roll
import com.willfp.ecocrates.crates.service.roll.RollEnvironment
import com.willfp.ecocrates.crates.service.roll.RollOptions
import com.willfp.ecocrates.crates.service.roll.RollPickContext
import com.willfp.ecocrates.rewards.service.Reward
import org.bukkit.entity.Player
import wiki.ecohub.core.price.ConfiguredPrice

/**
 * Opens a pouch through a session. Pouches have no rerolls and no placed crate.
 *
 * [pouch] The pouch being opened.
 */
class PouchSessionSource(
    private val pouch: Pouch,
    private val environment: RollEnvironment
) : SessionSource {
    override val maxRewards: Int
        get() = pouch.rollFactory.maxRewards

    override fun createRoll(
        player: Player,
        context: OpenContext,
        rewards: List<Reward>,
        isReroll: Boolean,
        pickContext: RollPickContext
    ): Roll = pouch.rollFactory.create(
        RollOptions(rewards, pouch, player, context, isReroll, environment)
            .apply { this.pickContext = pickContext }
    )

    override fun hidePlacedCrate(player: Player, context: OpenContext) = Unit

    override fun showPlacedCrate(player: Player, context: OpenContext) = Unit

    override fun deliver(player: Player, pick: OpenPick, amount: Int) {
        pouch.deliverPick(player = player, pick = pick, amount = amount)
    }

    override fun finishOpen(player: Player, rewards: List<Reward>) {
        pouch.finishOpen(player, rewards)
    }

    override fun canStartReroll(player: Player): Boolean = false

    override fun canReroll(player: Player, pick: OpenPick): Boolean = false

    override fun rerollPrice(pick: OpenPick): ConfiguredPrice = ConfiguredPrice.FREE

    override fun beginReroll(player: Player, method: OpenMethod, replacement: Reward, pick: PickInfo): Reward? = null
}
