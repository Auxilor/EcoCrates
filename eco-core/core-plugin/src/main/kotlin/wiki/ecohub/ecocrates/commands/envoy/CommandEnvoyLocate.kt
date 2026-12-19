package wiki.ecohub.ecocrates.commands.envoy

import wiki.ecohub.ecocrates.commands.CommandServices
import wiki.ecohub.ecocrates.envoys.service.session.SpawnedEnvoy
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import net.md_5.bungee.api.chat.ClickEvent
import net.md_5.bungee.api.chat.TextComponent
import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.world.TeleportationService
import wiki.ecohub.ui.text.StringUtils

/**
 * `/ecocrates envoy locate [number]` - lists the active envoy session's crate
 * spawns as clickable teleport commands, or teleports the sender directly to
 * one when given its number.
 */
internal fun CommandBuilder<CommandSender>.envoyLocateCommand(services: CommandServices) = playerSubcommand(
    name = "locate",
    permission = "ecocrates.command.envoy.locate"
) {
    executes {
        val session = services.envoySessions.active ?: fail("envoy-not-active")
        val spawns = session.spawns

        if (spawns.isEmpty()) {
            fail("envoy-locate-empty")
        }

        val index = args.getOrNull(0)?.toIntOrNull()

        if (index != null) {
            val spawn = spawns.getOrNull(index - 1) ?: fail("envoy-locate-empty")
            val message = services.plugin.langYml.getMessage("envoy-teleported")
                .replace(oldValue = "%number%", newValue = index.toString())

            services.teleport(sender, spawn.centeredLocation, message)
        } else {
            sender.sendMessage(
                services.plugin.langYml.getMessage("envoy-locate-header")
                    .withEnvoyPlaceholders(session.category)
            )

            for ((spawnIndex, spawn) in spawns.withIndex()) {
                sender.spigot().sendMessage(services.locateLine(spawnIndex + 1, spawn))
            }
        }
    }
}

private fun CommandServices.locateLine(number: Int, spawn: SpawnedEnvoy): TextComponent {
    val location = spawn.blockLocation
    val line = plugin.langYml.getMessage("envoy-locate-line", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
        .replace(oldValue = "%number%", newValue = number.toString())
        .withEnvoyPlaceholders(rarity = spawn.rarity)
        .replace(oldValue = "%world%", newValue = location.world?.name ?: "?")
        .replace(oldValue = "%x%", newValue = location.blockX.toString())
        .replace(oldValue = "%y%", newValue = location.blockY.toString())
        .replace(oldValue = "%z%", newValue = location.blockZ.toString())

    return TextComponent().apply {
        extra = TextComponent.fromLegacyText(StringUtils.format(line)).toList()
        clickEvent = ClickEvent(
            ClickEvent.Action.RUN_COMMAND,
            "/ecocrates envoy locate $number"
        )
    }
}

@Suppress("F004")
private fun CommandServices.teleport(player: Player, location: Location, message: String) {
    if (Prerequisite.HAS_FOLIA.isMet) {
        TeleportationService.teleport(player, location)
            .thenAccept { player.sendMessage(message) }
            .exceptionally { error ->
                plugin.logger.warning("Could not teleport to envoy: $error")
                null
            }
    } else {
        player.teleport(location)
        player.sendMessage(message)
    }
}
