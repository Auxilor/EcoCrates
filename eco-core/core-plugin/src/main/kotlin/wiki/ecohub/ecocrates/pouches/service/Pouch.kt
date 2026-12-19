package wiki.ecohub.ecocrates.pouches.service

import wiki.ecohub.ecocrates.api.event.PickInfo
import wiki.ecohub.ecocrates.api.event.PouchOpenEvent
import wiki.ecohub.ecocrates.api.event.PouchRewardEvent
import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.open.OpenContext
import wiki.ecohub.ecocrates.crates.service.open.OpenPick
import wiki.ecohub.ecocrates.crates.service.open.OpenSession
import wiki.ecohub.ecocrates.crates.service.open.planPicks
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.rewards.model.MultiRewardSettings
import wiki.ecohub.ecocrates.rewards.service.BonusChances
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import wiki.ecohub.ecocrates.rewards.service.SourceTypes
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.permissions.Permission
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.rules.trigger.TriggerData
import java.util.Objects
import wiki.ecohub.ecocrates.api.pouch.Pouch as PouchApi

/**
 * A pouch from the `pouches/` folder: an item that opens like a crate when used, with GUI rolls only
 * and no rerolls.
 *
 * [name] is the formatted name.
 *
 * In `canOpenAndNotify`: Failing conditions report through their own not-met-effects.
 */
class Pouch(
    override val id: String,
    override val name: String,
    val definition: PouchDefinition,
    preview: (RewardSource) -> Menu,
    private val services: PouchServices
) : RewardSource, KRegistrable, PouchApi {
    override val sourceType = SourceTypes.POUCH

    /** GUI rolls never read it. */
    override val rollHeight: Double = 0.0

    override val rarity: String
        get() = definition.rarity


    override val rewards: List<Reward>
        get() = definition.rewards.rewards

    override val bonusChances: BonusChances
        get() = definition.rewards.bonusChances

    override val multiRewardSettings: MultiRewardSettings
        get() = definition.rewards.multiRewardSettings

    val rollFactory: RollFactory<*>
        get() = definition.rewards.rollFactory

    val item: PouchItem
        get() = definition.item

    val permission: Permission
        get() = definition.access.permission

    val price: ConfiguredPrice
        get() = definition.access.price

    override val previewOnShift: Boolean
        get() = definition.access.previewOnShift

    override val rewardIds: List<String>
        get() = rewards.map { it.id }

    override val rollId: String
        get() = rollFactory.id

    override val permissionNode: String
        get() = permission.name

    override val pouchItem: ItemStack
        get() = item.item

    private val pouchValues: List<NamedValue> = listOf(
        NamedValue(identifier = "pouch", value = name),
        NamedValue(identifier = "pouch_id", value = id),
        NamedValue(identifier = "pouch_rarity", value = rarity)
    )

    private val previewMenu = preview(this)

    fun getOpens(player: OfflinePlayer): Int = player.profile.read(definition.opensKey)

    fun previewForPlayer(player: Player) {
        previewMenu.open(player)
    }

    /**
     * Opens the pouch [player] is holding, taking the price and the item once every pick is decided.
     *
     * The held item may have changed since it was captured (e.g. another
     * plugin modified the inventory during the event); re-read it so we
     * don't pay for or consume a pouch the player no longer holds.
     */
    fun open(player: Player, held: ItemStack) {
        if (canOpenAndNotify(player, held)) {
            val picks = planPicks(player) { pickNumber, reward, isBonus ->
                val event = PouchOpenEvent(player, this, reward, PickInfo(pickNumber, isBonus))
                Bukkit.getPluginManager().callEvent(event)
                event.takeUnless { it.isCancelled }
                    ?.let { services.resolver.resolve(reward = it.reward, fallback = reward) }
            }

            val current = player.inventory.itemInMainHand

            if (picks.isNotEmpty() && item.matches(current)) {
                price.pay(player)
                current.amount -= 1
                player.profile.write(definition.opensKey, getOpens(player) + 1)

                definition.effects.open?.trigger(
                    TriggerData(player = player, location = player.location)
                        .dispatch(player.toDispatcher())
                        .apply { addPlaceholders(pouchValues) }
                )

                services.state.sessions.start(
                    OpenSession(
                        this,
                        player,
                        picks,
                        OpenContext(OpenMethod.OTHER, player.eyeLocation, null),
                        PouchSessionSource(this, services.state.rollEnvironment),
                        services.state.openServices
                    )
                )
            }
        }
    }

    private fun canOpenAndNotify(player: Player, held: ItemStack): Boolean = when {
        !player.hasPermission(permission) -> {
            player.sendMessage(services.lang("no-pouch-permission").replace(oldValue = "%name%", newValue = name))
            false
        }

        services.state.openingPlayers.isOpening(player) || services.state.sessions.get(player) != null -> {
            false
        }

        hasRanOutOfRewards(player) -> {
            player.sendMessage(services.lang("all-rewards-used"))
            false
        }

        !definition.access.openConditions.areMetAndTrigger(
            TriggerData(
                player = player,
                location = player.location,
                item = held
            ).dispatch(player.toDispatcher())
        ) -> {
            false
        }

        !price.canAfford(player) -> {
            player.sendMessage(
                services.lang("pouch-cannot-afford")
                    .replace(oldValue = "%name%", newValue = name)
                    .replace(oldValue = "%price%", newValue = price.getDisplay(player))
            )
            false
        }

        else -> {
            true
        }
    }

    override fun handleFinish(player: Player, reward: Reward) {
        deliverPick(player = player, pick = OpenPick(number = 1, reward = reward, isBonus = false), amount = 1)
    }

    /** Gives one pick (or queues it if [player] is offline), firing [PouchRewardEvent] and the finish effects. */
    fun deliverPick(player: Player, pick: OpenPick, amount: Int) {
        if (!player.isOnline) {
            services.pendingRewards.queue(player, this, pick.reward)
            return
        }

        val event = PouchRewardEvent(player, this, pick.reward, PickInfo(pick.number, pick.isBonus))
        Bukkit.getPluginManager().callEvent(event)
        val reward = services.resolver.resolve(reward = event.reward, fallback = pick.reward)
        pick.reward = reward

        val pickValues = listOf(
            NamedValue("reward_number", pick.number),
            NamedValue("reward_amount", amount)
        )

        definition.effects.finish?.trigger(
            TriggerData(player = player)
                .dispatch(player.toDispatcher())
                .apply {
                    addPlaceholders(
                        pouchValues + listOf(
                            NamedValue(identifier = "reward", value = reward.name),
                            NamedValue(identifier = "reward_id", value = reward.id)
                        ) + pickValues
                    )
                }
        )

        reward.giveTo(player = player, sourceName = name, sourceId = id, extraPlaceholders = pickValues)
    }

    /** Runs the all-finish effects once for every reward of an open. */
    fun finishOpen(player: Player, rewards: List<Reward>) {
        definition.effects.allFinish?.trigger(
            TriggerData(player = player)
                .dispatch(player.toDispatcher())
                .apply {
                    addPlaceholders(
                        pouchValues + listOf(
                            NamedValue(identifier = "rewards", value = rewards.joinToString(", ") { it.name }),
                            NamedValue("reward_amount", rewards.size)
                        )
                    )
                }
        )
    }

    override fun equals(other: Any?): Boolean = other is Pouch && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)

    override fun toString(): String = "Pouch{id=$id}"

    override fun getID(): String = id
}
