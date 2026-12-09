package com.willfp.ecocrates.keys.integration

import com.willfp.ecocrates.api.key.KeysManager
import com.willfp.ecocrates.core.error.LoadReport
import com.willfp.ecocrates.core.persistence.CrateDataKeys
import com.willfp.ecocrates.core.registry.CategoryOptions
import com.willfp.ecocrates.core.registry.ConfigDrivenRegistry
import com.willfp.ecocrates.crates.service.Crate
import com.willfp.ecocrates.keys.service.KeyCatalogue
import com.willfp.ecocrates.keys.service.KeyGrants
import com.willfp.ecocrates.keys.service.KeyItemTag
import com.willfp.ecocrates.keys.service.KeyOwnerTag
import com.willfp.ecocrates.keys.service.SharedKey
import com.willfp.ecocrates.keys.ui.KeyDisplay
import com.willfp.ecocrates.keys.ui.KeyMenu
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.ui.display.DisplayModule

/** The key slice's objects, built once by the composition root and handed out from here. */
class KeyComponents(
    private val plugin: EcoPlugin,
    report: LoadReport,
    dataKeys: CrateDataKeys,
    findCrate: (String) -> Crate?
) {
    private val itemTag = KeyItemTag(plugin, ::find)

    val registry: ConfigDrivenRegistry<SharedKey> = ConfigDrivenRegistry(
        id = "key",
        directory = "keys",
        displayName = "keys",
        loader = KeyLoader(plugin, dataKeys, itemTag, KeyOwnerTag(plugin)),
        report = report,
        options = CategoryOptions(onBeforeReload = ::unregisterRecipes)
    )

    val menu: KeyMenu = KeyMenu(plugin, { registry.all() }, findCrate)

    val grants: KeyGrants = KeyGrants(plugin) { registry.all() }

    fun displayModule(): DisplayModule = KeyDisplay(plugin, itemTag)

    fun catalogue(): KeysManager = KeyCatalogue({ registry.all() }, registry::find, menu::open)

    /** If [itemStack] is a physical key of a loaded key. */
    fun isKey(itemStack: ItemStack): Boolean = itemTag.read(itemStack) != null

    private fun find(id: String): SharedKey? = registry.find(id)

    private fun unregisterRecipes() {
        registry.all().forEach { key -> key.recipe?.let { Recipes.unregister(it) } }
    }
}
