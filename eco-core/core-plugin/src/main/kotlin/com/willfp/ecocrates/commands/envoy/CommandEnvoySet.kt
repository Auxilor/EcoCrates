package com.willfp.ecocrates.commands.envoy

import com.willfp.ecocrates.envoy.Envoys
import com.willfp.ecocrates.envoy.spawn.EnvoyPoints
import com.willfp.ecocrates.envoy.spawn.SpawnLocationMode
import com.willfp.ecocrates.envoy.withEnvoyPlaceholders
import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext

/**
 * `/ecocrates envoy set <category> [current|x y z]` - adds a spawn point for a
 * points-mode envoy category, targeting the block the player is looking at by
 * default.
 */
internal fun CommandBuilder<CommandSender>.envoySetCommand() = playerSubcommand(
    name = "set",
    permission = "ecocrates.command.envoy.set"
) {
    executes {
        val category = argument(0, "must-specify-envoy", "invalid-envoy") { Envoys[it] }

        if (category.locationMode != SpawnLocationMode.POINTS) {
            fail("envoy-not-points-mode")
        }

        val number = EnvoyPoints.add(category.id, pointLocation())

        sender.sendMessage(
            plugin.langYml.getMessage("envoy-point-set")
                .replace("%number%", number.toString())
                .withEnvoyPlaceholders(category)
        )
    }

    completes {
        when (args.size) {
            1 -> Envoys.values().filter { it.locationMode == SpawnLocationMode.POINTS }.map { it.id }
            2 -> listOf("current")
            else -> emptyList()
        }
    }
}

/**
 * Either the block the player is looking at ("current" or no argument),
 * or explicit x y z coordinates in the player's own world.
 */
private fun CommandContext<Player>.pointLocation(): Location {
    if (args.size < 2 || args[1].equals("current", ignoreCase = true)) {
        return sender.getTargetBlockExact(10)?.location ?: fail("must-target-block")
    }

    if (args.size < 4) {
        fail("invalid-coordinates")
    }

    val x = args[1].toIntOrNull() ?: fail("invalid-coordinates")
    val y = args[2].toIntOrNull() ?: fail("invalid-coordinates")
    val z = args[3].toIntOrNull() ?: fail("invalid-coordinates")

    return Location(sender.world, x.toDouble(), y.toDouble(), z.toDouble())
}
