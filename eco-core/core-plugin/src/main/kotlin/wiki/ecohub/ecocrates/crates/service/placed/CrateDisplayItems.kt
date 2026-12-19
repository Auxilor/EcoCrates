package wiki.ecohub.ecocrates.crates.service.placed

import wiki.ecohub.ecocrates.crates.service.roll.RollItems
import org.bukkit.entity.Entity
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Marks the item entities used for the idle display above a placed crate.
 *
 * Kept apart from [RollItems] because a display item is adopted again after a
 * restart rather than swept, and because the placed crate scan has to be able
 * to tell the two kinds apart.
 */
class CrateDisplayItems(private val plugin: EcoPlugin) {

    private val pdcKey by lazy { plugin.namespacedKeyFactory.create("display_item") }

    fun mark(entity: Entity) {
        entity.setMetadata(METADATA_KEY, plugin.metadataValueFactory.create(true))
        entity.persistentDataContainer.set(pdcKey, PersistentDataType.BYTE, 1)
    }

    fun isDisplayItem(entity: Entity): Boolean =
        entity.hasMetadata(METADATA_KEY) || entity.persistentDataContainer.has(pdcKey, PersistentDataType.BYTE)

    companion object {
        const val METADATA_KEY = "ecocrates-display-item"
    }
}
