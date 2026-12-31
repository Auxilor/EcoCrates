package wiki.ecohub.ecocrates.envoys.integration

import wiki.ecohub.ecocrates.envoys.service.EnvoyItem
import wiki.ecohub.ecocrates.envoys.service.EnvoyItemTags
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe

/**
 * Registers an enabled start flare or compass as a custom item with its optional recipe.
 * A disabled one is never registered, so it holds no item ID or live recipe.
 */
class EnvoyItemLoader(
    private val plugin: EcoPlugin,
    private val tags: EnvoyItemTags
) {
    fun flare(categoryId: String, config: Config, toGetKey: PersistentDataKey<Int>): EnvoyItem {
        val item = @LookupKey("ecocrates:<envoy>_flare") CustomItem(
            plugin.namespacedKeyFactory.create("${categoryId}_flare"),
            { tags.isFlareFor(it, categoryId) },
            baseItem(config).apply { tags.setFlareCategoryId(this, categoryId) }
        ).apply { register() }

        return EnvoyItem(item, recipe("${categoryId}_flare", config, item.getItem().clone()), toGetKey)
    }

    fun compass(categoryId: String, config: Config, toGetKey: PersistentDataKey<Int>): EnvoyItem {
        val item = @LookupKey("ecocrates:<envoy>_compass") CustomItem(
            plugin.namespacedKeyFactory.create("${categoryId}_compass"),
            { tags.isCompassFor(it, categoryId) },
            baseItem(config).apply { tags.setCompassCategoryId(this, categoryId) }
        ).apply { register() }

        return EnvoyItem(item, recipe("${categoryId}_compass", config, item.getItem().clone()), toGetKey)
    }

    private fun baseItem(config: Config): ItemStack =
        ItemStackBuilder(Items.lookup(config.getString("item")))
            .addLoreLines(config.getFormattedStrings("lore"))
            .build()

    private fun recipe(key: String, config: Config, item: ItemStack): CraftingRecipe? {
        val crafting = config.getSubsectionOrNull("crafting")
        val recipeStrings = crafting?.getStrings("recipe").orEmpty()

        return if (crafting == null || !crafting.getBool("enabled") || recipeStrings.isEmpty()) {
            null
        } else {
            Recipes.createAndRegisterRecipe(
                plugin,
                key,
                item,
                recipeStrings,
                crafting.getStringOrNull("permission"),
                crafting.getBool("shapeless")
            )
        }
    }
}
