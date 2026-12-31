package wiki.ecohub.ecocrates.keys.integration

import wiki.ecohub.ecocrates.core.error.LoadContext
import wiki.ecohub.ecocrates.core.item.withConfigName
import wiki.ecohub.ecocrates.core.persistence.CrateDataKeys
import wiki.ecohub.ecocrates.core.registry.ConfigLoader
import wiki.ecohub.ecocrates.keys.service.KeyAppearance
import wiki.ecohub.ecocrates.keys.service.KeyItemTag
import wiki.ecohub.ecocrates.keys.service.KeyMenuClicks
import wiki.ecohub.ecocrates.keys.service.KeyMenuSettings
import wiki.ecohub.ecocrates.keys.service.KeyOwnerTag
import wiki.ecohub.ecocrates.keys.service.KeyStorage
import wiki.ecohub.ecocrates.keys.service.SharedKey
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe

/** Loads one file from `keys/`, registering its custom item and recipe. */
class KeyLoader(
    private val plugin: EcoPlugin,
    private val keys: CrateDataKeys,
    private val itemTag: KeyItemTag,
    private val owners: KeyOwnerTag
) : ConfigLoader<SharedKey> {
    override fun load(id: String, config: Config, context: LoadContext): SharedKey {
        val isCustomItem = config.getBool("use-custom-item")
        val item = item(id, config, isCustomItem)

        return SharedKey(
            id = id,
            appearance = KeyAppearance(
                item = item,
                isCustomItem = isCustomItem,
                isTradeable = config.getBool("tradeable"),
                lore = config.getFormattedStrings("lore"),
                recipe = recipe(id, config, item)
            ),
            storage = KeyStorage(virtualKeys = keys.virtualKeys(id), toGet = keys.keysToGet(id)),
            menu = menu(id, config),
            owners = owners
        )
    }

    private fun item(id: String, config: Config, isCustomItem: Boolean): TestableItem =
        if (isCustomItem) {
            Items.lookup(config.getString("item"))
        } else {
            @LookupKey("ecocrates:<key>_key")
            CustomItem(
                plugin.namespacedKeyFactory.create("${id}_key"),
                { itemTag.readId(it) == id && itemTag.read(it) != null },
                Items.lookup(config.getString("item")).getItem().clone().apply { itemTag.write(this, id) }
            ).apply { register() }
        }

    private fun recipe(id: String, config: Config, item: TestableItem): CraftingRecipe? {
        val recipeStrings = config.getStrings("recipe")

        return if (!config.getBool("craftable") || recipeStrings.isEmpty()) {
            null
        } else {
            Recipes.createAndRegisterRecipe(
                plugin,
                "${id}_key",
                item.getItem().clone(),
                recipeStrings,
                config.getStringOrNull("recipe-permission"),
                config.getBool("shapeless")
            )
        }
    }

    private fun menu(id: String, config: Config) = KeyMenuSettings(
        isEnabled = config.getBool("keygui.enabled"),
        page = config.getInt("keygui.page").coerceAtLeast(1),
        position = config.getInt("keygui.row") to config.getInt("keygui.column"),
        icon = ItemStackBuilder(Items.lookup(config.getString("keygui.item"))).build()
            .withConfigName(config, "keygui.name"),
        lore = config.getStrings("keygui.lore"),
        clicks = KeyMenuClicks(
            crateId = config.getString("keygui.crate").ifEmpty { id },
            leftClickOpens = config.getBool("keygui.left-click-opens"),
            rightClickPreviews = config.getBool("keygui.right-click-previews"),
            shiftRightOpensAll = config.getBool("keygui.shift-right-click-open-all"),
            shiftLeftMessage = config.getFormattedStrings("keygui.shift-left-click-message")
        )
    )
}
