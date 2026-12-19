package wiki.ecohub.ecocrates.pouches.integration

import wiki.ecohub.ecocrates.api.pouch.PouchesManager
import wiki.ecohub.ecocrates.core.error.LoadReport
import wiki.ecohub.ecocrates.core.persistence.CrateDataKeys
import wiki.ecohub.ecocrates.core.placeholders.PlaceholderSource
import wiki.ecohub.ecocrates.core.registry.CategoryOptions
import wiki.ecohub.ecocrates.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocrates.crates.integration.CrateReaders
import wiki.ecohub.ecocrates.pouches.service.Pouch
import wiki.ecohub.ecocrates.pouches.service.PouchCatalogue
import wiki.ecohub.ecocrates.pouches.service.PouchItemTag
import wiki.ecohub.ecocrates.pouches.service.PouchServices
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
