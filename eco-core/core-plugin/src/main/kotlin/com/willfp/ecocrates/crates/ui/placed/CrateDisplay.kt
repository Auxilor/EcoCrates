package com.willfp.ecocrates.crates.ui.placed

import com.willfp.ecocrates.core.lifecycle.Tickable
import com.willfp.ecocrates.crates.service.placed.PlacedCrate
import com.willfp.ecocrates.crates.service.placed.PlacedCrates
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.world.isInLoadedChunk
import wiki.ecohub.game.world.runOwned

/**
 * Ticks every placed crate. The timers only fire the tick: each crate's own work runs on
 * the region owning its location, which on Folia is not the thread the timer fires on.
 */
class CrateDisplay(
    private val plugin: EcoPlugin,
    private val placedCrates: PlacedCrates
) : Tickable {
    @Volatile
    private var tick = 0

    override val tickInterval: Long = 1

    override fun tick() {
        val tick = tick
        val loadedCrates = placedCrates.values().filter { it.location.isInLoadedChunk }

        for (crate in loadedCrates) {
            crate.location.runOwned(plugin) {
                if (crate.location.isInLoadedChunk) {
                    crate.tick(tick)
                }
            }
        }

        plugin.scheduler.async().run { tickAsync(loadedCrates, tick) }

        this.tick++
    }

    private fun tickAsync(loadedCrates: List<PlacedCrate>, tick: Int) {
        for (crate in loadedCrates) {
            crate.location.runOwned(plugin) { crate.tickAsync(tick) }
        }
    }
}
