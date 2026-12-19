package wiki.ecohub.ecocrates.envoys.integration

import wiki.ecohub.ecocrates.api.event.EnvoyOpenEvent
import wiki.ecohub.ecocrates.envoys.service.EnvoyCooldowns
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.ecocrates.envoys.service.session.SpawnedEnvoy
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import wiki.ecohub.ecocrates.rewards.service.RewardResolver
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.player.PlayerInteractEvent
import wiki.ecohub.core.plugin.EcoPlugin
import kotlin.math.ceil
import wiki.ecohub.core.stdlib.NamedValue

private const val TICKS_PER_SECOND = 20.0

/**
 * Handles right-clicking a spawned envoy crate to collect its reward, and blocks it from being mined.
 *
 * In `collect`: Remove the crate before giving the reward so effects that teleport
 * or move the player can't race the despawn. This does not end the
 * session yet, even if it was the last crate - see below.
 *
 * In `collect`: Pass the envoy placeholders down so the reward's OWN win-effects can
 * use %envoy_rarity% the same way they already use %reward%.
 *
 * In `collect`: Only now, after the collecting player's own effects and reward have
 * gone out, do we let the session's end-effects (the "envoy is over"
 * broadcast) fire - otherwise they'd beat the collector's own message
 * on the final crate.
 */
class EnvoyListener(
    private val plugin: EcoPlugin,
    private val sessions: EnvoySessions,
    private val cooldowns: EnvoyCooldowns,
    private val resolver: RewardResolver
) : Listener {
    @EventHandler
    fun handleClick(event: PlayerInteractEvent) {
        val block = event.clickedBlock?.takeIf { event.action == Action.RIGHT_CLICK_BLOCK }
        val spawn = block?.let { sessions.active?.spawnAt(it.location) }

        if (spawn != null) {
            event.isCancelled = true
            collect(event.player, spawn)
        }
    }

    /** Envoy crates can't be mined - they're removed by collecting them. */
    @EventHandler
    fun handleBreak(event: BlockBreakEvent) {
        val session = sessions.active ?: return

        session.spawnAt(event.block.location) ?: return

        event.isCancelled = true
    }

    private fun collect(player: Player, spawn: SpawnedEnvoy) {
        val rarity = spawn.rarity
        val cooldown = cooldowns.remainingCollection(player, rarity)

        if (cooldown > 0) {
            player.sendMessage(
                plugin.langYml.getMessage("envoy-on-cooldown")
                    .replace(oldValue = "%seconds%", newValue = ceil(cooldown / TICKS_PER_SECOND).toInt().toString())
                    .withEnvoyPlaceholders(spawn.category, rarity)
            )
            return
        }

        val reward = rarity.randomReward(player)

        if (reward == null) {
            player.sendMessage(
                plugin.langYml.getMessage("envoy-no-rewards")
                    .withEnvoyPlaceholders(spawn.category, rarity)
            )
            return
        }

        val event = EnvoyOpenEvent(player, spawn.category, rarity, reward, spawn.centeredLocation)
        Bukkit.getPluginManager().callEvent(event)
        val given = resolver.resolve(reward = event.reward, fallback = reward)

        cooldowns.applyCollection(player, rarity)
        sessions.active?.recordCollection(player)

        val sessionEmptied = sessions.collect(spawn)

        rarity.triggerOpenEffects(player, spawn.centeredLocation, given)

        given.giveTo(
            player = player,
            sourceName = spawn.category.name,
            sourceId = spawn.category.id,
            extraPlaceholders = listOf(
                NamedValue(identifier = "envoy_category", value = spawn.category.name),
                NamedValue(identifier = "envoy_rarity", value = rarity.displayName)
            )
        )

        if (sessionEmptied) {
            sessions.end()
        }
    }
}
