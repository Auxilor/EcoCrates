package wiki.ecohub.ecocrates.pouches.integration

import wiki.ecohub.ecocrates.core.error.LoadContext
import wiki.ecohub.ecocrates.core.permission.ChildPermissions
import wiki.ecohub.ecocrates.core.persistence.CrateDataKeys
import wiki.ecohub.ecocrates.core.registry.ConfigLoader
import wiki.ecohub.ecocrates.crates.integration.CrateReaders
import wiki.ecohub.ecocrates.crates.model.roll.RollValidation
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.crates.service.roll.Rolls
import wiki.ecohub.ecocrates.pouches.service.Pouch
import wiki.ecohub.ecocrates.pouches.service.PouchAccess
import wiki.ecohub.ecocrates.pouches.service.PouchDefinition
import wiki.ecohub.ecocrates.pouches.service.PouchEffects
import wiki.ecohub.ecocrates.pouches.service.PouchItem
import wiki.ecohub.ecocrates.pouches.service.PouchItemTag
import wiki.ecohub.ecocrates.pouches.service.PouchRewards
import wiki.ecohub.ecocrates.pouches.service.PouchServices
import wiki.ecohub.ecocrates.rewards.service.BonusChances
import wiki.ecohub.ecocrates.rewards.service.Reward
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects

/** Loads one file from `pouches/`, registering its custom item and recipe. */
class PouchLoader(
    private val plugin: EcoPlugin,
    private val dataKeys: CrateDataKeys,
    private val references: PouchReferences,
    private val itemTag: PouchItemTag,
    private val readers: CrateReaders,
    private val services: PouchServices
) : ConfigLoader<Pouch> {
    override fun load(id: String, config: Config, context: LoadContext): Pouch {
        val pouch = Pouch(
            id = id,
            name = config.getFormattedString("name"),
            definition = PouchDefinition(
                rarity = config.getFormattedString("rarity"),
                rewards = rewards(id, config),
                item = item(id, config.getSubsection("item")),
                access = access(id, config),
                effects = effects(id, config),
                opensKey = dataKeys.pouchOpens(id)
            ),
            preview = { readers.previews.build(config, it) },
            services = services
        )

        if (pouch.bonusChances.isUnsortedFor(pouch.multiRewardSettings.bonusChanceMode)) {
            plugin.logger.warning(
                "Pouch '$id' has bonus-chances that are not in descending order; they are sorted for the overall mode."
            )
        }

        return pouch
    }

    private fun rewards(id: String, config: Config) = PouchRewards(
        rewards = config.getStrings("rewards").mapNotNull { references.findReward(it) },
        bonusChances = BonusChances(config.getStrings("bonus-chances")),
        multiRewardSettings = readers.multiRewards.read(config),
        rollFactory = rollFactory(id, config)
    )

    private fun rollFactory(id: String, config: Config): RollFactory {
        val rolls = references.rolls
        val resolution = RollValidation.resolveGuiRoll(config.getString("roll")) { rolls[it]?.isGuiRoll }
        resolution.warning?.let { plugin.logger.warning("Pouch '$id' $it") }
        return requireNotNull(rolls[resolution.id])
    }

    private fun item(id: String, config: Config): PouchItem {
        val testableItem = @LookupKey("ecocrates:pouch_<pouch>") CustomItem(
            plugin.namespacedKeyFactory.create("pouch_$id"),
            { itemTag.read(it) == id },
            ItemStackBuilder(Items.lookup(config.getString("item")))
                .addLoreLines(config.getFormattedStrings("lore"))
                .build()
                .also { itemTag.write(it, id) }
        ).apply { register() }

        return PouchItem(
            pouchId = id,
            testableItem = testableItem,
            recipe = recipe(id, config, testableItem.getItem().clone()),
            toGetKey = dataKeys.pouchesToGet(id),
            lang = { plugin.langYml.getMessage(it) }
        )
    }

    private fun recipe(id: String, config: Config, item: ItemStack): CraftingRecipe? {
        val crafting = config.getSubsectionOrNull("crafting")
        val recipeStrings = crafting?.getStrings("recipe").orEmpty()

        return if (crafting == null || !crafting.getBool("enabled") || recipeStrings.isEmpty()) {
            null
        } else {
            Recipes.createAndRegisterRecipe(
                plugin,
                "pouch_$id",
                item,
                recipeStrings,
                crafting.getStringOrNull("permission"),
                crafting.getBool("shapeless")
            )
        }
    }

    private fun access(id: String, config: Config) = PouchAccess(
        permission = ChildPermissions.getOrRegister(
            name = "ecocrates.pouch.$id",
            description = "Allows opening the $id pouch",
            parent = "ecocrates.pouch.*"
        ),
        price = config.getSubsectionOrNull("price")
            ?.let { ConfiguredPrice.create(it) }
            ?: ConfiguredPrice.FREE,
        openConditions = Conditions.compile(
            config.getSubsections("open-conditions"),
            ViolationContext(plugin, "Pouch $id Open Conditions")
        ),
        previewOnShift = config.getBool("preview-on-shift")
    )

    private fun effects(id: String, config: Config) = PouchEffects(
        open = Effects.compileChain(
            config.getSubsections("open-effects"),
            NormalExecutorFactory.create(),
            ViolationContext(plugin, "Pouch $id Opening Effects")
        ),
        finish = Effects.compileChain(
            config.getSubsections("finish-effects"),
            NormalExecutorFactory.create(),
            ViolationContext(plugin, "Pouch $id Finish Effects")
        ),
        allFinish = Effects.compileChain(
            config.getSubsections("all-finish-effects"),
            NormalExecutorFactory.create(),
            ViolationContext(plugin, "Pouch $id All Finish Effects")
        )
    )
}

/** What a pouch config can refer to. */
class PouchReferences(
    val findReward: (String) -> Reward?,
    val rolls: Rolls
)
