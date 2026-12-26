package wiki.ecohub.ecocrates.envoys.service.session

import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyRarity
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.entity.BlockDisplay
import org.bukkit.entity.Item
import org.bukkit.util.Vector
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.game.world.runOwned
import wiki.ecohub.provider.hologram.Hologram
import wiki.ecohub.provider.hologram.HologramManager
import java.util.UUID

/**
 * One envoy crate standing in the world.
 *
 * Unlike a placed crate, an envoy owns the block it stands on - it places it
 * on spawn and clears it back to air on despawn.
 *
 * `tickFall`: Moves a falling crate down one step. Returns true while it is still in the air.
 */
class SpawnedEnvoy(
    val category: EnvoyCategory,
    val rarity: EnvoyRarity,
    val blockLocation: Location,
    private val plugin: EcoPlugin
) {
    val centeredLocation: Location = blockLocation.clone().apply {
        x = blockX + 0.5
        y = blockY + 0.5
        z = blockZ + 0.5
    }

    /**
     * Identifies this crate's locator-bar waypoint. Not persisted - waypoints
     * are per-viewer and re-sent when a compass is activated, so a fresh ID
     * after a restart is harmless.
     */
    val waypointId: UUID = UUID.randomUUID()

    @Volatile
    private var hologram: Hologram? = null

    @Volatile
    private var item: Item? = null

    @Volatile
    private var despawned = false

    @Volatile
    private var fallingDisplay: BlockDisplay? = null

    private var fallOffset = 0.0

    /**
     * Places the block and starts the visuals. [withFireworks] is false when
     * restoring a session after a restart, so a reload doesn't re-fire every
     * firework in the session at once, and the crate is placed without falling.
     */
    fun place(withFireworks: Boolean) {
        val fall = category.fall

        if (!withFireworks || fall == null) {
            land(withFireworks)
            return
        }

        val world = blockLocation.world ?: return land(true)

        rarity.block.place(blockLocation)
        val blockData = blockLocation.block.blockData
        blockLocation.block.type = Material.AIR

        fallOffset = fall.height
        val start = blockLocation.clone().add(0.0, fallOffset, 0.0)
        fallingDisplay = world.spawn(start, BlockDisplay::class.java) { display ->
            display.block = blockData
            display.isPersistent = false
            display.teleportDuration = 1
        }
    }

    private fun land(withFireworks: Boolean) {
        rarity.block.place(blockLocation)

        if (withFireworks) {
            rarity.fireworks.spawn(centeredLocation)
            rarity.spawnSound?.playAt(centeredLocation)
        }
    }

    fun tick(tick: Int) {
        if (despawned) {
            return
        }

        if (tickFall()) {
            return
        }

        tickHologram()
        tickItemDisplay(tick)
    }

    private fun tickFall(): Boolean {
        val display = fallingDisplay
        val fall = category.fall

        if (display != null && fall != null) {
            fallOffset -= fall.speed

            if (fallOffset > 0) {
                display.teleportRegionAware(blockLocation.clone().add(0.0, fallOffset, 0.0))
            } else {
                display.remove()
                fallingDisplay = null
                land(true)
            }
        }

        return display != null && fall != null && fallOffset > 0
    }

    /**
     * Runs on the region owning the block, which also serialises it with [tick].
     *
     * The spawn locator guarantees the block was air before we placed it,
     * so clearing it back to air always restores the world.
     */
    fun despawn() {
        blockLocation.runOwned(plugin) {
            if (!despawned) {
                despawned = true

                hologram?.remove()
                hologram = null
                item?.remove()
                item = null
                fallingDisplay?.remove()
                fallingDisplay = null

                blockLocation.block.type = Material.AIR
            }
        }
    }

    private fun tickHologram() {
        if (hologram != null) {
            return
        }

        hologram = HologramManager.createHologram(
            centeredLocation.clone().add(0.0, rarity.hologramHeight, 0.0),
            listOf(rarity.hologramMessage)
        )
    }

    private fun tickItemDisplay(tick: Int) {
        val isDue = rarity.itemDisplayEnabled && rarity.rewards.isNotEmpty() && tick % rarity.itemDisplayDelay == 0
        val world = centeredLocation.world

        if (isDue && world != null) {
            showRandomReward(world)
        }
    }

    private fun showRandomReward(world: World) {
        val reward = rarity.rewards.random()
        val displayLocation = centeredLocation.clone().add(0.0, rarity.itemDisplayHeight, 0.0)

        val current = item

        if (current == null || current.isDead) {
            item = world.dropItem(displayLocation, reward.getDisplay()).apply {
                isPersistent = false
                velocity = Vector(0.0, 0.0, 0.0)
                pickupDelay = Int.MAX_VALUE
                setGravity(false)
                isCustomNameVisible = true
            }
        }

        item?.apply {
            itemStack = reward.getDisplay()
            customName = rarity.itemDisplayName.replace(oldValue = "%reward%", newValue = reward.displayName)
            isCustomNameVisible = true
            teleportRegionAware(displayLocation)
        }
    }

    override fun toString() =
        "SpawnedEnvoy{category=${category.id},rarity=${rarity.id},location=$blockLocation}"
}
