package com.willfp.ecocrates.pouches.integration

import com.willfp.ecocrates.api.pouch.PouchesManager
import com.willfp.ecocrates.core.error.LoadReport
import com.willfp.ecocrates.core.persistence.CrateDataKeys
import com.willfp.ecocrates.core.placeholders.PlaceholderSource
import com.willfp.ecocrates.core.registry.CategoryOptions
import com.willfp.ecocrates.core.registry.ConfigDrivenRegistry
import com.willfp.ecocrates.crates.integration.CrateReaders
import com.willfp.ecocrates.pouches.service.Pouch
import com.willfp.ecocrates.pouches.service.PouchCatalogue
import com.willfp.ecocrates.pouches.service.PouchItemTag
import com.willfp.ecocrates.pouches.service.PouchServices
import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.recipe.crafting.Recipes

/** The pouch slice's objects, built once by the composition root and handed out from here. */
class PouchComponents(
    private val plugin: EcoPlugin,
    report: LoadReport,
    dataKeys: CrateDataKeys,
    references: PouchReferences,
    readers: CrateReaders,
    services: PouchServices
) {
    private val itemTag = PouchItemTag(plugin)

    val registry: ConfigDrivenRegistry<Pouch> = ConfigDrivenRegistry(
        id = "pouch",
        directory = "pouches",
        displayName = "pouches",
        loader = PouchLoader(plugin, dataKeys, references, itemTag, readers, services),
        report = report,
        options = CategoryOptions(onBeforeReload = ::unregisterRecipes)
    )

    fun listener(): Listener = PouchListener(plugin, itemTag, registry::find)

    fun placeholders(): PlaceholderSource = PouchPlaceholders { registry.all() }

    fun catalogue(): PouchesManager = PouchCatalogue({ registry.all() }, registry::find, itemTag)

    /** Gives a joining player the pouches queued for them while they were offline. */
    fun grantPending(player: Player) {
        registry.all().forEach { it.item.grantPending(player) }
    }

    /** If [itemStack] is a pouch. */
    fun isPouch(itemStack: ItemStack): Boolean = itemTag.read(itemStack) != null

    private fun unregisterRecipes() {
        registry.all().forEach { pouch -> pouch.item.recipe?.let { Recipes.unregister(it) } }
    }
}
