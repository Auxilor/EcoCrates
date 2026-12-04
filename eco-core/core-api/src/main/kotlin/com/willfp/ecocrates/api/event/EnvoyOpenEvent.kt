package com.willfp.ecocrates.api.event

import com.willfp.ecocrates.api.envoy.EnvoyCategory
import com.willfp.ecocrates.api.envoy.EnvoyRarity
import com.willfp.ecocrates.api.reward.Reward
import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired when a player collects an envoy crate, after the reward has been
 * rolled but before it is given, so listeners can swap it.
 */
class EnvoyOpenEvent(
    val player: Player,
    val category: EnvoyCategory,
    val rarity: EnvoyRarity,
    var reward: Reward,
    val location: Location
) : Event() {
    override fun getHandlers(): HandlerList = handlerListInstance

    companion object {
        private val handlerListInstance = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlerListInstance
    }
}
