package wiki.ecohub.ecocrates.crates.service.roll

import wiki.ecohub.ecocrates.crates.integration.RollItemListener
import org.bukkit.Bukkit
import org.bukkit.entity.Entity
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.FoliaSupport
import java.util.UUID

/**
 * Marks the item entities used for roll animations.
 *
 * The marker is written to persistent data as well as metadata, tagged with
 * the id of the server session that spawned it, because metadata does not
 * survive a restart and an orphan has to be told apart from a running roll.
 */
class RollItems(private val plugin: EcoPlugin) {

    private val pdcKey by lazy { plugin.namespacedKeyFactory.create("roll_item_session") }

    private val sessionId = UUID.randomUUID().toString()

    fun mark(entity: Entity) {
        entity.setMetadata(METADATA_KEY, plugin.metadataValueFactory.create(true))
        entity.persistentDataContainer.set(pdcKey, PersistentDataType.STRING, sessionId)
    }

    fun isRollItem(entity: Entity): Boolean =
        entity.hasMetadata(METADATA_KEY) || entity.persistentDataContainer.has(pdcKey, PersistentDataType.STRING)

    /** Whether [entity] is a roll item left behind by a previous server session. */
    fun isOrphaned(entity: Entity): Boolean {
        val session = entity.persistentDataContainer.get(pdcKey, PersistentDataType.STRING) ?: return false
        return session != sessionId
    }

    /**
     * Skipped on Folia, where no one thread may read every world's entities. The
     * chunk load sweep in [RollItemListener] still catches orphans there.
     */
    fun sweepLoadedChunks() {
        if (FoliaSupport.isUnsupported("Sweeping orphaned roll items on enable")) {
            return
        }

        for (world in Bukkit.getWorlds()) {
            world.entities
                .filter { isOrphaned(it) }
                .forEach { it.remove() }
        }
    }

    companion object {
        const val METADATA_KEY = "ecocrates-roll-item"
    }
}
