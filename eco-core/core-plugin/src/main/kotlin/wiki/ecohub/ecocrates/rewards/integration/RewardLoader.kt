package wiki.ecohub.ecocrates.rewards.integration

import wiki.ecohub.ecocrates.core.error.LoadContext
import wiki.ecohub.ecocrates.core.permission.ChildPermissions
import wiki.ecohub.ecocrates.core.persistence.CrateDataKeys
import wiki.ecohub.ecocrates.core.registry.ConfigLoader
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardDefinition
import wiki.ecohub.ecocrates.rewards.service.RewardDisplay
import wiki.ecohub.ecocrates.rewards.service.RewardLimits
import wiki.ecohub.ecocrates.rewards.service.RewardServices
import wiki.ecohub.ecocrates.rewards.service.RewardStats
import wiki.ecohub.ecocrates.rewards.service.RewardWeighting
import org.bukkit.Material
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.MaterialTestableItem
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.effect.Effects

/** Loads one file from `rewards/`. */
class RewardLoader(
    private val plugin: EcoPlugin,
    private val keys: CrateDataKeys,
    private val services: RewardServices
) : ConfigLoader<Reward> {
    override fun load(id: String, config: Config, context: LoadContext): Reward = Reward(
        id = id,
        name = config.getFormattedString("name"),
        definition = RewardDefinition(
            display = display(config),
            limits = RewardLimits(
                maxWins = config.getInt("max-wins"),
                maxPerOpen = config.getIntOrNull("max-per-open") ?: -1,
                isBonusEligible = config.getBoolOrNull("bonus-eligible") != false,
                isRerollable = config.getBoolOrNull("rerollable") != false
            ),
            weighting = RewardWeighting(
                weight = { player -> config.getDoubleFromExpression("weight.value", player) },
                permission = ChildPermissions.getOrRegister(
                    name = "ecocrates.rewards.$id",
                    description = "Allows getting $id as a reward",
                    parent = "ecocrates.rewards.*"
                ),
                isMultiplied = config.getBool("weight.permission-multipliers")
            ),
            stats = RewardStats(winsKey = keys.rewardWins(id), totalWinsKey = keys.rewardTotalWins(id)),
            winEffects = Effects.compileChain(
                config.getSubsections("win-effects"),
                NormalExecutorFactory.create(),
                ViolationContext(plugin, "Reward $id Win Effects")
            )
        ),
        services = services
    )

    private fun display(config: Config) = RewardDisplay(
        displayName = config.getFormattedString("display.name"),
        baseItem = ItemStackBuilder(
            Items.lookup(config.getString("display.item"))
                .let { if (it is EmptyTestableItem) MaterialTestableItem(Material.STONE) else it }
        ).setDisplayName(config.getString("display.name"))
            .build(),
        lore = config.getStrings("display.lore"),
        keepsLore = !config.getBool("display.dont-keep-lore")
    )
}
