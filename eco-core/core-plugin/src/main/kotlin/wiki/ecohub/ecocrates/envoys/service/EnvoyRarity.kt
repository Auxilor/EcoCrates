package wiki.ecohub.ecocrates.envoys.service

import wiki.ecohub.ecocrates.envoys.ui.EnvoyFireworks
import wiki.ecohub.ecocrates.rewards.service.Reward
import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.entity.Player
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.sound.AbstractPlayableSound
import wiki.ecohub.math.weight.weightedRandom
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ecocrates.api.envoy.EnvoyRarity as EnvoyRarityApi

/**
 * One rarity of an envoy's crates: how likely it is, what it gives and how its crate looks.
 *
 * [categoryName] The formatted name of the envoy it belongs to.
 */
class EnvoyRarity(
    override val categoryId: String,
    val categoryName: String,
    override val id: String,
    private val drop: RarityDrop,
    private val look: RarityLook
) : EnvoyRarityApi {
    override val displayName: String
        get() = drop.displayName

    override val weight: Double
        get() = drop.weight

    override val collectionCooldown: Int
        get() = drop.collectionCooldown

    val rewards: List<Reward>
        get() = drop.rewards

    override val rewardIds: List<String>
        get() = rewards.map { it.id }

    val block: TestableBlock
        get() = look.block

    val hologramMessage: String
        get() = look.hologram.message

    val hologramHeight: Double
        get() = look.hologram.height

    val itemDisplayEnabled: Boolean
        get() = look.itemDisplay.isEnabled

    val itemDisplayHeight: Double
        get() = look.itemDisplay.height

    val itemDisplayDelay: Int
        get() = look.itemDisplay.delay

    val itemDisplayName: String
        get() = look.itemDisplay.name

    val fireworks: EnvoyFireworks
        get() = look.fireworks

    val spawnSound: AbstractPlayableSound<*>?
        get() = look.spawnSound

    val showOnCompass: Boolean
        get() = look.compass.isShown

    val compassColor: Color?
        get() = look.compass.color

    /** A reward that [player] can still win, or null if none is left. */
    fun randomReward(player: Player): Reward? =
        rewards.map { it.getRewardWeight(player) }
            .filter { it.weight > 0 }
            .weightedRandom { it.effectiveWeight }
            ?.reward

    fun triggerOpenEffects(player: Player, location: Location, reward: Reward) {
        drop.openEffects?.trigger(
            TriggerData(player = player, location = location)
                .dispatch(player.toDispatcher())
                .apply {
                    addPlaceholders(
                        listOf(
                            NamedValue(identifier = "envoy_category", value = categoryName),
                            NamedValue(identifier = "envoy_rarity", value = displayName),
                            NamedValue(identifier = "reward", value = reward.name),
                            NamedValue(identifier = "reward_id", value = reward.id)
                        )
                    )
                }
        )
    }

    override fun toString() = "EnvoyRarity{category=$categoryId,id=$id}"
}

/**
 * What collecting a crate of a rarity gives.
 *
 * [collectionCooldown] Ticks before the same player can collect this rarity again.
 */
class RarityDrop(
    val displayName: String,
    val weight: Double,
    val collectionCooldown: Int,
    val rewards: List<Reward>,
    val openEffects: Chain?
)

/** How a rarity's crate looks in the world and on the compass. */
class RarityLook(
    val block: TestableBlock,
    val hologram: RarityHologram,
    val itemDisplay: RarityItemDisplay,
    val fireworks: EnvoyFireworks,
    val spawnSound: AbstractPlayableSound<*>?,
    val compass: RarityCompass
)

/** The hologram above a rarity's crate. */
class RarityHologram(
    val message: String,
    val height: Double
)

/** The floating item above a rarity's crate that shows a random reward every [delay] ticks. */
class RarityItemDisplay(
    val isEnabled: Boolean,
    val height: Double,
    val delay: Int,
    val name: String
)

/** How a rarity's crates show on an envoy compass. */
class RarityCompass(
    val isShown: Boolean,
    val color: Color?
)
