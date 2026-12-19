package wiki.ecohub.ecocrates.crates.ui.roll

import wiki.ecohub.ecocrates.crates.model.roll.RewardStagger
import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.roll.Roll
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.crates.service.roll.RollOptions
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.entity.Entity
import org.bukkit.entity.Item
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.teleportRegionAware
import java.util.concurrent.atomic.AtomicInteger

private const val ARRIVAL_SLACK = 0.5
private const val PICKUP_PITCH = 1.2f
private const val AMBIENT_INTERVAL = 8
private const val AMBIENT_VOLUME = 0.6f

/**
 * A courier entity is spawned at the crate holding the won reward, flies it over to
 * the player, and hands it off. The entity comes from eco's entity lookup, so it can
 * be any vanilla type or a custom entity from another plugin. With several rewards the
 * one courier carries them all and hands them over one after another.
 */
class RollDelivery private constructor(
    options: RollOptions
) : Roll {
    private val plugin = options.environment.plugin
    private val rollItems = options.environment.rollItems
    override val rewards: List<Reward> = options.rewards
    override val source: RewardSource = options.source
    override val player: Player = options.player
    override val location: Location = options.location
    override val isReroll: Boolean = options.isReroll
    override val method: OpenMethod = options.method

    override val reward: Reward = rewards.first()

    private val courierEntity = Entities.lookup(plugin.configYml.getString("rolls.delivery.entity"))

    private val spawnDistance = plugin.configYml.getDouble("rolls.delivery.spawn-distance")
    private val spawnHeight = plugin.configYml.getDouble("rolls.delivery.spawn-height")
    private val speed = plugin.configYml.getDouble("rolls.delivery.speed").coerceAtLeast(0.01)
    private val hoverHeight = plugin.configYml.getDouble("rolls.delivery.hover-height")
    private val handOverTime = plugin.configYml.getInt("rolls.delivery.hand-over-time")
    private val handOverTotal = handOverTime * rewards.size
    private val timeout = RewardStagger.lockTick(
        index = rewards.size - 1,
        firstLock = plugin.configYml.getInt("rolls.delivery.timeout"),
        gap = handOverTime
    )

    private var courier: Entity? = null

    // Only used when the courier has no hands to put the reward in.
    private var carriedItem: Item? = null

    private var timeSpentHandingOver = 0
    private var hasArrived = false

    private val heldIndex = AtomicInteger(0)

    /**
     * Start behind the crate, relative to the player, so the courier flies towards them.
     *
     * Entities without equipment carry the reward as a passenger instead.
     */
    @Suppress("DEPRECATION")
    override fun roll() {
        val world = location.world!!

        val awayFromPlayer = location.toVector()
            .subtract(player.location.toVector())
            .setY(0.0)

        val offset = if (awayFromPlayer.lengthSquared() < 0.01) {
            Vector(spawnDistance, 0.0, 0.0)
        } else {
            awayFromPlayer.normalize().multiply(spawnDistance)
        }

        val spawnLocation = location.clone()
            .add(offset)
            .add(0.0, spawnHeight, 0.0)

        val spawned = courierEntity.spawn(spawnLocation)

        spawned.isSilent = true
        spawned.isInvulnerable = true
        spawned.isPersistent = false
        spawned.setGravity(false)
        rollItems.mark(spawned)

        if (spawned is LivingEntity) {
            spawned.setAI(false)
            spawned.isCollidable = false
            spawned.canPickupItems = false
            spawned.removeWhenFarAway = true
            spawned.equipment?.setItemInMainHand(reward.getDisplay(player, source))
        }

        if (spawned !is LivingEntity || spawned.equipment == null) {
            val item = world.dropItem(spawnLocation, reward.getDisplay(player, source))

            item.pickupDelay = Int.MAX_VALUE
            item.setGravity(false)
            item.isCustomNameVisible = true
            item.customName = reward.displayName
            rollItems.mark(item)

            spawned.addPassenger(item)
            carriedItem = item
        }

        courier = spawned

        player.closeInventory()
        player.playSound(player.location, Sound.ENTITY_ALLAY_ITEM_TAKEN, 1.0f, 1.0f)
    }

    /**
     * Step towards the player and turn to face them as it goes.
     */
    override fun tick(tick: Int) {
        val courier = this.courier

        if (courier == null || !courier.isValid) {
            hasArrived = true
            timeSpentHandingOver = handOverTotal + 1
            return
        }

        val target = player.location.clone().add(0.0, hoverHeight, 0.0)
        val delta = target.toVector().subtract(courier.location.toVector())

        if (delta.length() <= speed + ARRIVAL_SLACK) {
            if (!hasArrived) {
                hasArrived = true
                player.playSound(player.location, Sound.ENTITY_ITEM_PICKUP, 1.0f, PICKUP_PITCH)
            }

            timeSpentHandingOver++
            holdNext(courier)
            return
        }

        val next = courier.location.clone().add(delta.clone().normalize().multiply(speed))
        next.direction = delta

        courier.teleportRegionAware(next)

        if (tick % AMBIENT_INTERVAL == 0) {
            player.playSound(player.location, Sound.ENTITY_ALLAY_AMBIENT_WITH_ITEM, AMBIENT_VOLUME, 1.0f)
        }
    }

    @Suppress("DEPRECATION")
    private fun holdNext(courier: Entity) {
        val index = RewardStagger.lockedCount(
            tick = timeSpentHandingOver,
            firstLock = handOverTime,
            gap = handOverTime,
            count = rewards.lastIndex
        )

        if (heldIndex.getAndSet(index) == index) {
            return
        }

        val next = rewards[index]

        if (courier is LivingEntity) {
            courier.equipment?.setItemInMainHand(next.getDisplay(player, source))
        }

        carriedItem?.let { item ->
            item.itemStack = next.getDisplay(player, source)
            item.customName = next.displayName
        }

        player.playSound(player.location, Sound.ENTITY_ITEM_PICKUP, 1.0f, PICKUP_PITCH)
    }

    override fun shouldContinueTicking(tick: Int): Boolean =
        timeSpentHandingOver <= handOverTotal && tick < timeout

    override fun onFinish() {
        carriedItem?.remove()
        carriedItem = null

        courier?.remove()
        courier = null
    }

    object Factory : RollFactory<RollDelivery>("delivery") {
        override val maxRewards = Int.MAX_VALUE

        override fun create(options: RollOptions): RollDelivery = RollDelivery(options)
    }
}
