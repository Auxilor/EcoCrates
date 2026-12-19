package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.api.crate.CratePermissions
import wiki.ecohub.ecocrates.api.crate.CrateSettings
import wiki.ecohub.ecocrates.api.crate.PayToOpenSettings
import wiki.ecohub.ecocrates.api.crate.PlacedSettings
import wiki.ecohub.ecocrates.api.crate.RerollSettings
import wiki.ecohub.ecocrates.crates.service.open.OpenPick
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrate
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.keys.service.SharedKey
import wiki.ecohub.ecocrates.rewards.model.MultiRewardSettings
import wiki.ecohub.ecocrates.rewards.service.BonusChances
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import wiki.ecohub.ecocrates.rewards.service.SourceTypes
import org.bukkit.Location
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.permissions.Permission
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.menus.menu.Menu
import java.util.Objects
import wiki.ecohub.ecocrates.api.crate.Crate as CrateApi

/**
 * A configured crate: its rewards, key, roll, placed display and open rules. Opening is done by
 * [CrateOpener] and giving rewards by [CrateRewarding]; the methods here are the crate's own view of them.
 *
 * [id] is the crate's config-file ID and [name] its formatted name.
 */
class Crate(
    override val id: String,
    override val name: String,
    val definition: CrateDefinition,
    preview: (RewardSource) -> Menu,
    internal val services: CrateServices
) : KRegistrable, RewardSource, CrateApi {
    override val sourceType = SourceTypes.CRATE

    val sharedKey: SharedKey
        get() = definition.sharedKey

    override val rewards: List<Reward>
        get() = definition.rewards.rewards

    override val bonusChances: BonusChances
        get() = definition.rewards.bonusChances

    override val multiRewardSettings: MultiRewardSettings
        get() = definition.rewards.multiRewardSettings

    override val rollHeight: Double
        get() = definition.placement.randomReward.height

    val rollFactory: RollFactory<*>
        get() = definition.rewards.rollFactory

    val permission: Permission
        get() = definition.access.permission

    val rerollPermission: Permission
        get() = definition.access.rerollPermission

    val canPayToOpen: Boolean
        get() = definition.access.payToOpen.isEnabled

    val priceToOpen: Double
        get() = definition.access.payToOpen.price

    val currencyType: String
        get() = definition.access.payToOpen.currency

    val isShiftRightClickOpenAllEnabled: Boolean
        get() = definition.placement.isShiftRightClickOpenAllEnabled

    /**
     * The leaderboard ranking players by how many times they have opened this crate, or null
     * when leaderboards are disabled or before the first reload has registered it.
     */
    @Volatile
    var leaderboard: Leaderboard? = null
        internal set

    /** The last player to win a reward from this crate, or null if nobody has yet. */
    val lastWinner: OfflinePlayer?
        get() = definition.stats.lastWinner()

    /** The reward the [lastWinner] won, or null if nobody has won yet or it no longer exists. */
    val lastReward: Reward?
        get() = definition.stats.lastRewardId()?.let(services.findReward)

    override val keyId: String
        get() = sharedKey.id

    override val rewardIds: List<String>
        get() = rewards.map { it.id }

    override val rollId: String
        get() = rollFactory.id

    override val bonusChanceExpressions: List<String>
        get() = bonusChances.expressions

    override val settings: CrateSettings = CrateSettings(
        permissions = CratePermissions(open = permission.name, reroll = rerollPermission.name),
        payToOpen = PayToOpenSettings(
            isEnabled = definition.access.payToOpen.isEnabled,
            price = definition.access.payToOpen.price,
            currency = definition.access.payToOpen.currency
        ),
        rerolls = RerollSettings(
            isEnabled = definition.access.rerollProfile.enabled,
            maxRerolls = definition.access.rerollProfile.maxRerolls
        ),
        placed = PlacedSettings(
            isShiftRightClickOpenAllEnabled = definition.placement.isShiftRightClickOpenAllEnabled,
            isOpenAllEffectsPerKey = definition.placement.isOpenAllEffectsPerKey,
            isShowingRandomReward = definition.placement.randomReward.isEnabled
        )
    )

    private val previewMenu = preview(this)

    /**
     * Opens this crate for [player] via [method], checking affordability, the open permission and
     * open conditions first, then consuming the payment or key on success.
     */
    fun openWithMethod(
        player: Player,
        method: OpenMethod,
        location: Location? = null,
        placedCrate: PlacedCrate? = null
    ) {
        services.opener.openWithMethod(this, player, method, OpenTarget(location, placedCrate))
    }

    /**
     * Starts an open for [player], who is assumed to have paid.
     *
     * @return `false` if the player has run out of rewards, already has a crate open, or the open was
     * cancelled; `true` once rolling starts.
     */
    fun open(
        player: Player,
        method: OpenMethod,
        location: Location? = null,
        placedCrate: PlacedCrate? = null
    ): Boolean = services.opener.open(this, player, method, OpenTarget(location, placedCrate))

    /** Opens this crate's read-only preview menu for [player]. */
    fun previewForPlayer(player: Player) {
        previewMenu.open(player)
    }

    override fun handleFinish(player: Player, reward: Reward) {
        deliver(player = player, pick = OpenPick(number = 1, reward = reward, isBonus = false), amount = 1)
    }

    override fun equals(other: Any?): Boolean = other is Crate && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)

    override fun toString(): String = "Crate{id=$id}"

    override fun getID(): String = id
}
