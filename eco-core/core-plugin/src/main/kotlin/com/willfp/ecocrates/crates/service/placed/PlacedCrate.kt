package com.willfp.ecocrates.crates.service.placed

import com.willfp.ecocrates.crates.model.HologramFrame
import com.willfp.ecocrates.crates.service.Crate
import com.willfp.ecocrates.rewards.service.Reward
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.provider.hologram.Hologram
import wiki.ecohub.provider.hologram.HologramManager
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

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

    @Suppress("DEPRECATION")
    private fun tickRandomReward(tick: Int) {
        if (!placement.randomReward.isEnabled || crate.rewards.isEmpty()) {
            return
        }

        val world = location.world ?: return

        // Returns true if [item] now points at an entity it wasn't pointing at before.
        fun ensureItemSpawned(reward: Reward): Boolean {
            val previous = item
            // clear the other items, but not roll animation items
            item?.run {
                getNearbyEntities(0.5, 0.5, 0.5).filterIsInstance<Item>()
                    .filter { !it.hasGravity() && !environment.rollItems.isRollItem(it) }
                    .forEach { it.remove() }
            }

            if (item == null) {
                val scan = world.getNearbyEntities(
                    location.clone().add(0.0, placement.randomReward.height, 0.0),
                    0.5, 0.5, 0.5
                ).filterIsInstance<Item>()
                    // Roll animation items float here too, and adopting one would
                    // both corrupt the roll and leave the crate without a preview.
                    .firstOrNull { !it.hasGravity() && !environment.rollItems.isRollItem(it) }

                if (scan != null) {
                    environment.displayItems.mark(scan)
                    item = scan
                }
            }

            if (item == null || item?.isDead == true) {
                val entity = world.dropItem(
                    location.clone().add(0.0, placement.randomReward.height, 0.0),
                    reward.getDisplay()
                )
                entity.velocity = Vector(0.0, 0.0, 0.0)
                entity.pickupDelay = Int.MAX_VALUE
                entity.setGravity(false)
                entity.isCustomNameVisible = true
                entity.customName = placement.randomReward.name.replace("%reward%", reward.displayName)
                environment.displayItems.mark(entity)
                item = entity
            }

            return item !== previous
        }

        if (tick % placement.randomReward.delay == 0) {
            val reward = crate.rewards.random()

            /*
            Spawn item if item is gone
             */
            val isNewItem = ensureItemSpawned(reward)

            item?.itemStack = reward.getDisplay()
            item?.customName = placement.randomReward.name.replace("%reward%", reward.displayName)
            item?.isCustomNameVisible = true
            item?.teleportRegionAware(location.clone().add(0.0, placement.randomReward.height, 0.0))

            if (isNewItem) {
                hideNewItemFromHiddenPlayers()
            }
        }
    }

    private fun tickParticles(tick: Int) {
        for ((particle, animation) in placement.particles.toList()) { // Anti ConcurrentModification
            animation.spawnParticle(location, tick, particle)
        }
    }

    override fun toString(): String {
        return "PlacedCrate{crate=$crate,location=$location}"
    }
}
