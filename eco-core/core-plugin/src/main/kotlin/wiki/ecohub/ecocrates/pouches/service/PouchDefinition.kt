package wiki.ecohub.ecocrates.pouches.service

import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.rewards.model.MultiRewardSettings
import wiki.ecohub.ecocrates.rewards.service.BonusChances
import wiki.ecohub.ecocrates.rewards.service.Reward
import org.bukkit.permissions.Permission
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.condition.ConditionList

/** Everything a pouch config sets, parsed once by the loader. */
class PouchDefinition(
    val rarity: String,
    val rewards: PouchRewards,
    val item: PouchItem,
    val access: PouchAccess,
    val effects: PouchEffects,
    val opensKey: PersistentDataKey<Int>
)

/** What a pouch gives and which GUI roll shows it. */
class PouchRewards(
    val rewards: List<Reward>,
    val bonusChances: BonusChances,
    val multiRewardSettings: MultiRewardSettings,
    val rollFactory: RollFactory<*>
)

/** Who can open a pouch and what it costs. */
class PouchAccess(
    val permission: Permission,
    val price: ConfiguredPrice,
    val openConditions: ConditionList,
    val previewOnShift: Boolean
)

/** The effect chains a pouch runs when it opens. */
class PouchEffects(
    val open: Chain?,
    val finish: Chain?,
    val allFinish: Chain?
)
