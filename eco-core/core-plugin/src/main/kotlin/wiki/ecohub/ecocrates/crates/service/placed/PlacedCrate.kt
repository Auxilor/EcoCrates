package wiki.ecohub.ecocrates.crates.service.placed

import wiki.ecohub.ecocrates.crates.model.HologramFrame
import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.roll.RollItems
import wiki.ecohub.ecocrates.rewards.service.Reward
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.provider.hologram.Hologram
import wiki.ecohub.provider.hologram.HologramManager
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private const val NEARBY_RADIUS = 0.5

private fun rewardName(template: String, reward: Reward): String =
    template.replace(oldValue = "%reward%", newValue = reward.displayName)

@Suppress("DEPRECATION")
private fun spawnDisplayItem(world: World, at: Location, reward: Reward, nameTemplate: String): Item {
    val entity = world.dropItem(at, reward.getDisplay())
    entity.velocity = Vector(0.0, 0.0, 0.0)
    entity.pickupDelay = Int.MAX_VALUE
    entity.setGravity(false)
    entity.isCustomNameVisible = true
    entity.customName = rewardName(nameTemplate, reward)
    return entity
}

private fun isStrayDisplayItem(entity: Item, rollItems: RollItems): Boolean =
    !entity.hasGravity() && !rollItems.isRollItem(entity)

/**
 * A crate placed in the world, with its hologram, particles and random reward display item.
 *
 * `ensureItemSpawned`: Returns true if `item` now points at an entity it wasn't pointing at before.
 * It clears the other display items, but not roll animation items: those float here too, and adopting
 * one would both corrupt the roll and leave the crate without a preview. The item is spawned if gone.
 *
 * `tickParticles`: Iterates a copy of the particles, to avoid a ConcurrentModificationException.
 */
class PlacedCrate(
    val crate: Crate,
    blockLocation: Location,
    private val environment: PlacedCrateEnvironment
) {
    private val plugin = environment.plugin

    private val placement = crate.definition.placement

    // Center the location, they're mutable because bukkit is bad at designing APIs.
    val location = blockLocation.clone().apply {
        x += 0.5
        y += 0.5
        z += 0.5
    }

    @Volatile
    private var hologram: Hologram? = null

    @Volatile
    private var currentFrame: HologramFrame? = null

    @Volatile
    private var item: Item? = null

    // Players who should not see the preview hologram/item, e.g. while they're rolling.
    private val hiddenFrom: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    @Volatile
    private var removed = false

    internal fun tick(tick: Int) {
        if (removed) {
            return
        }

        tickRandomReward(tick)
        tickHolograms(tick)
    }

    internal fun tickAsync(tick: Int) {
        tickParticles(tick)
    }

    internal fun onRemove() {
        removed = true
        hologram?.remove()
        hologram = null
        item?.let { it.runOwned(plugin) { it.remove() } }
        item = null
        hiddenFrom.clear()
    }

    private fun tickHolograms(tick: Int) {
        if (hologram == null) {
            hologram = HologramManager.createHologram(
                location.clone().add(0.0, placement.hologram.height, 0.0),
                placement.hologram.frames
                    .firstOrNull()
                    ?.lines
                    .orEmpty()
            )
        }

        var frameToShow: HologramFrame? = null

        for (hologramFrame in placement.hologram.frames) {
            if (hologramFrame.tick <= tick % placement.hologram.ticks) {
                frameToShow = hologramFrame
            }
        }

        if (currentFrame != frameToShow && frameToShow != null) {
            currentFrame = frameToShow
            @Suppress("USELESS_ELVIS")
            hologram?.setContents(frameToShow.lines ?: emptyList())
        }
    }

    // Hologram and entity hide state both persist for the lifetime of what they're
    // hiding, so this is only needed when the preview item is replaced by a new entity.
    private fun hideNewItemFromHiddenPlayers() {
        val item = item ?: return

        for (uuid in hiddenFrom) {
            val player = Bukkit.getPlayer(uuid) ?: continue
            player.runOwned(plugin) { player.hideEntity(plugin, item) }
        }
    }

    @Suppress("DEPRECATION")
    fun hideFrom(player: Player) {
        hiddenFrom.add(player.uniqueId)
        hologram?.hide(player)
        item?.let { player.hideEntity(plugin, it) }
    }

    @Suppress("DEPRECATION")
    fun showTo(player: Player) {
        hiddenFrom.remove(player.uniqueId)
        hologram?.show(player)
        item?.let { player.showEntity(plugin, it) }
    }

    private val itemLocation: Location
        get() = location.clone().add(0.0, placement.randomReward.height, 0.0)

    @Suppress("DEPRECATION")
    private fun tickRandomReward(tick: Int) {
        val world = location.world
        val isDue = placement.randomReward.isEnabled &&
            crate.rewards.isNotEmpty() &&
            tick % placement.randomReward.delay == 0

        if (world != null && isDue) {
            val reward = crate.rewards.random()

            val isNewItem = ensureItemSpawned(world, reward)

            item?.itemStack = reward.getDisplay()
            item?.customName = rewardName(placement.randomReward.name, reward)
            item?.isCustomNameVisible = true
            item?.teleportRegionAware(itemLocation)

            if (isNewItem) {
                hideNewItemFromHiddenPlayers()
            }
        }
    }

    private fun ensureItemSpawned(world: World, reward: Reward): Boolean {
        val previous = item

        item?.run {
            getNearbyEntities(NEARBY_RADIUS, NEARBY_RADIUS, NEARBY_RADIUS)
                .filterIsInstance<Item>()
                .filter { isStrayDisplayItem(it, environment.rollItems) }
                .forEach { it.remove() }
        }

        if (item == null) {
            val scan = world.getNearbyEntities(itemLocation, NEARBY_RADIUS, NEARBY_RADIUS, NEARBY_RADIUS)
                .filterIsInstance<Item>()
                .firstOrNull { isStrayDisplayItem(it, environment.rollItems) }

            if (scan != null) {
                environment.displayItems.mark(scan)
                item = scan
            }
        }

        if (item == null || item?.isDead == true) {
            item = spawnDisplayItem(world, itemLocation, reward, placement.randomReward.name)
                .also { environment.displayItems.mark(it) }
        }

        return item !== previous
    }

    private fun tickParticles(tick: Int) {
        for ((particle, animation) in placement.particles.toList()) {
            animation.spawnParticle(location, tick, particle)
        }
    }

    override fun toString(): String = "PlacedCrate{crate=$crate,location=$location}"
}
