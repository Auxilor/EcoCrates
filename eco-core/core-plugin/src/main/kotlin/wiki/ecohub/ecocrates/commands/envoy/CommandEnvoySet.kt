package wiki.ecohub.ecocrates.commands.envoy

import wiki.ecohub.ecocrates.commands.CommandServices
import wiki.ecohub.ecocrates.envoys.model.SpawnLocationMode
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext

/**
 * `/ecocrates envoy set <category> [current|x y z]` - adds a spawn point for a
 * points-mode envoy category, targeting the block the player is looking at by
 * default ("current" or no argument), or explicit x y z coordinates in the player's own world.
 */
internal fun CommandBuilder<CommandSender>.envoySetCommand(services: CommandServices) = playerSubcommand(
    name = "set",
    permission = "ecocrates.command.envoy.set"
) {
    executes {
        val category = argument(
            index = 0,
            missingKey = "must-specify-envoy",
            invalidKey = "invalid-envoy"
        ) { services.envoys.find(it) }

        if (category.locationMode != SpawnLocationMode.POINTS) {
            fail("envoy-not-points-mode")
        }

        val number = services.envoyPoints.add(category.id, pointLocation())

        sender.sendMessage(
            services.plugin.langYml.getMessage("envoy-point-set")
                .replace(oldValue = "%number%", newValue = number.toString())
                .withEnvoyPlaceholders(category)
        )
    }

    completes {
        when (args.size) {
            1 -> services.envoys.all().filter { it.locationMode == SpawnLocationMode.POINTS }.map { it.id }
            2 -> listOf("current")
            else -> emptyList()
        }
    }
}

private const val TARGET_RANGE = 10

private const val COORDINATE_ARGS = 4

private fun CommandContext<Player>.pointLocation(): Location {
    if (args.size < 2 || args[1].equals("current", ignoreCase = true)) {
        return sender.getTargetBlockExact(TARGET_RANGE)?.location ?: fail("must-target-block")
    }

    if (args.size < COORDINATE_ARGS) {
        fail("invalid-coordinates")
    }

    val x = args[1].toIntOrNull() ?: fail("invalid-coordinates")
    val y = args[2].toIntOrNull() ?: fail("invalid-coordinates")
    val z = args[3].toIntOrNull() ?: fail("invalid-coordinates")

    return Location(sender.world, x.toDouble(), y.toDouble(), z.toDouble())
}
