package wiki.ecohub.ecocrates.crates.ui.roll

import wiki.ecohub.ecocrates.crates.service.OpenMethod
import wiki.ecohub.ecocrates.crates.service.roll.Roll
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.crates.service.roll.RollOptions
import wiki.ecohub.ecocrates.rewards.service.Reward
import wiki.ecohub.ecocrates.rewards.service.RewardSource
import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.lerp
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.PI

private const val SOUND_INTERVAL = 4
private const val SOUND_VOLUME = 0.8f
private const val MIN_PITCH = 0.6
private const val MAX_PITCH = 2.0
private const val EJECT_LIFT = 0.3
private const val EJECT_VOLUME = 0.7f
private const val EJECT_PITCH = 0.6f

/**
 * Items spiral inwards and upwards around the crate, and the funnel throws out a
 * loser on every pass until only the winners are left at the top.
 * It throws out one loser per pass, keeping the winners until the funnel closes.
 * The funnel is topped up with filler rewards. One slot is reserved for each winning reward.
 */
class RollVortex private constructor(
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

    private val itemCount = RingItems.count(
        configured = plugin.configYml.getInt("rolls.vortex.items"),
        minimum = 2,
        rewards = rewards.size
    )
    private val startRadius = plugin.configYml.getDouble("rolls.vortex.start-radius")
    private val endRadius = plugin.configYml.getDouble("rolls.vortex.end-radius")
    private val startHeight = plugin.configYml.getDouble("rolls.vortex.start-height")
    private val endHeight = plugin.configYml.getDouble("rolls.vortex.end-height")
    private val spinsPerSecond = plugin.configYml.getDouble("rolls.vortex.spins-per-second")
    private val duration = plugin.configYml.getInt("rolls.vortex.duration").coerceAtLeast(1)
    private val ejectVelocity = plugin.configYml.getDouble("rolls.vortex.eject-velocity")
    private val rewardHoldTime = plugin.configYml.getInt("rolls.vortex.reward-hold-time")
    private val timeout = plugin.configYml.getInt("rolls.vortex.timeout")

    private val fillerItems = source.getRandomRewards(player, itemCount - rewards.size)

    // Losers are thrown clear one at a time, spread evenly across the funnel.
    private val ejectInterval = (duration / (itemCount - rewards.size + 1)).coerceAtLeast(1)

    private val center = location.toVector()

    private val orbiting = CopyOnWriteArrayList<Item>()
    private val ejected = CopyOnWriteArrayList<Item>()
    private val winners = CopyOnWriteArrayList<Item>()

    private var timeSpentHolding = 0

    @Suppress("DEPRECATION")
    override fun roll() {
        val world = location.world!!
        val fillers = fillerItems.iterator()

        player.closeInventory()

        for (rewardIndex in RingItems.order(itemCount = itemCount, rewards = rewards.size)) {
            val item = if (rewardIndex == RingItems.FILLER) fillers.next() else rewards[rewardIndex]
            val entity = world.dropItem(location, item.getDisplay(player, source))

            entity.pickupDelay = Int.MAX_VALUE
            entity.setGravity(false)
            entity.isCustomNameVisible = true
            entity.customName = item.displayName
            rollItems.mark(entity)
            orbiting.add(entity)

            if (rewardIndex != RingItems.FILLER) {
                winners.add(entity)
            }
        }
    }

    override fun tick(tick: Int) {
        orbiting.removeIf { !it.isValid }

        if (orbiting.isEmpty() || winners.any { !it.isValid }) {
            timeSpentHolding = rewardHoldTime + 1
            return
        }

        val progress = (tick.toDouble() / duration).coerceAtMost(1.0)
        val radius = lerp(a = startRadius, b = endRadius, t = progress)
        val height = lerp(a = startHeight, b = endHeight, t = progress)
        val angle = 2 * PI / orbiting.size

        for ((index, item) in orbiting.withIndex()) {
            val theta = angle * index + spinsPerSecond * 2 * PI * tick / 20

            val target = center.clone().add(
                Vector(
                    NumberUtils.fastSin(theta) * radius,
                    height,
                    NumberUtils.fastCos(theta) * radius
                )
            )

            item.velocity = Vector(0, 0, 0)
            item.teleportRegionAware(target.toLocation(item.world))
        }

        if (tick > 0 && tick % ejectInterval == 0 && orbiting.size > winners.size) {
            eject(orbiting.first { it !in winners })
        }

        if (orbiting.size == winners.size) {
            timeSpentHolding++
        }

        if (tick % SOUND_INTERVAL == 0) {
            player.playSound(
                player.location,
                Sound.BLOCK_NOTE_BLOCK_PLING,
                SOUND_VOLUME,
                lerp(a = MIN_PITCH, b = MAX_PITCH, t = progress).toFloat()
            )
        }
    }

    private fun eject(item: Item) {
        orbiting.remove(item)
        ejected.add(item)

        item.setGravity(true)
        item.velocity = item.location.toVector()
            .subtract(center)
            .normalize()
            .multiply(ejectVelocity)
            .setY(EJECT_LIFT)

        player.playSound(player.location, Sound.ENTITY_ITEM_PICKUP, EJECT_VOLUME, EJECT_PITCH)
    }

    override fun shouldContinueTicking(tick: Int): Boolean = timeSpentHolding <= rewardHoldTime && tick < timeout

    override fun onFinish() {
        orbiting.forEach { it.remove() }
        ejected.forEach { it.remove() }
    }

    class Factory(private val plugin: EcoPlugin) : RollFactory<RollVortex>("vortex") {
        override val maxRewards: Int
            get() = RingItems.capacity(plugin.configYml.getInt("rolls.vortex.items"))

        override fun create(options: RollOptions): RollVortex = RollVortex(options)
    }
}
