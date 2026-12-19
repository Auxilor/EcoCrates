package wiki.ecohub.ecocrates.crates.service.open

import wiki.ecohub.ecocrates.api.event.PickInfo
import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.roll.Roll
import wiki.ecohub.ecocrates.crates.service.roll.RollPickContext
import wiki.ecohub.ecocrates.rewards.service.Reward
import org.bukkit.entity.Player
import wiki.ecohub.core.price.ConfiguredPrice

/**
 * What an [OpenSession] needs from the source it opens: a crate or a pouch.
 */
interface SessionSource {
    /** The most rewards one roll of this source shows at once. */
    val maxRewards: Int

    /**
     * Makes the roll that shows [rewards], the first of which is the roll's main reward.
     *
     * @param player The opening player.
     * @param context Where and how the open happens.
     * @param rewards The rewards the roll shows.
     * @param isReroll If the roll replays one pick after a reroll.
     * @param pickContext Where [rewards] sit in the open.
     * @return The roll, not yet started.
     */
    fun createRoll(
        player: Player,
        context: OpenContext,
        rewards: List<Reward>,
        isReroll: Boolean,
        pickContext: RollPickContext
    ): Roll

    /**
     * Hides the placed crate of [context] from [player] while a roll plays, if this source asks for it.
     *
     * @param player The opening player.
     * @param context Where and how the open happens.
     */
    fun hidePlacedCrate(player: Player, context: OpenContext)

    /**
     * Shows the placed crate of [context] to [player] again once a roll ends.
     *
     * @param player The opening player.
     * @param context Where and how the open happens.
     */
    fun showPlacedCrate(player: Player, context: OpenContext)

    /**
     * Gives one pick of an open (or queues it if [player] is offline), firing the source's reward
     * event and finish effects.
     *
     * @param player The player receiving the reward.
     * @param pick The pick to give.
     * @param amount The number of rewards in the open.
     */
    fun deliver(player: Player, pick: OpenPick, amount: Int)

    /**
     * Runs the all-finish effects once for every reward of an open.
     *
     * @param player The opening player.
     * @param rewards Every reward of the open.
     */
    fun finishOpen(player: Player, rewards: List<Reward>)

    /**
     * If a reroll can start for [player] now.
     *
     * @param player The opening player.
     * @return If a reroll can start.
     */
    fun canStartReroll(player: Player): Boolean

    /**
     * If [player] can be offered a reroll of [pick] now.
     *
     * @param player The opening player.
     * @param pick The pick to reroll.
     * @return If the reroll can be offered.
     */
    fun canReroll(player: Player, pick: OpenPick): Boolean

    /**
     * The price of the next reroll of [pick].
     *
     * @param pick The pick to reroll.
     * @return The price.
     */
    fun rerollPrice(pick: OpenPick): ConfiguredPrice

    /**
     * Fires the open event for a reroll and counts the reroll as an open.
     *
     * @param player The opening player.
     * @param method How the open was paid for.
     * @param replacement The reward the reroll picked.
     * @param pick Which pick is rerolled.
     * @return The event's reward, or null if the reroll was cancelled.
     */
    fun beginReroll(player: Player, method: OpenMethod, replacement: Reward, pick: PickInfo): Reward?
}
