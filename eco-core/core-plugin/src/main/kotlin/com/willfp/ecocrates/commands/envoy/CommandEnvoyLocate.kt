package com.willfp.ecocrates.commands.envoy

import com.willfp.ecocrates.envoy.session.EnvoySessions
import com.willfp.ecocrates.envoy.withEnvoyPlaceholders
import net.md_5.bungee.api.chat.ClickEvent
import net.md_5.bungee.api.chat.TextComponent
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.world.TeleportationService
import wiki.ecohub.ui.text.StringUtils

/**
 * `/ecocrates envoy locate [number]` - lists the active envoy session's crate
 * spawns as clickable teleport commands, or teleports the sender directly to
 * one when given its number.
 */
internal fun CommandBuilder<CommandSender>.envoyLocateCommand() = playerSubcommand(
    name = "locate",
    permission = "ecocrates.command.envoy.locate"
) {
    executes {
        val session = EnvoySessions.active ?: fail("envoy-not-active")
        val spawns = session.spawns

        if (spawns.isEmpty()) {
            fail("envoy-locate-empty")
        }

        val index = args.getOrNull(0)?.toIntOrNull()

        if (index != null) {
            val spawn = spawns.getOrNull(index - 1) ?: fail("envoy-locate-empty")
            val message = plugin.langYml.getMessage("envoy-teleported")
                .replace("%number%", index.toString())

            if (Prerequisite.HAS_FOLIA.isMet) {
                TeleportationService.teleport(sender, spawn.centeredLocation)
                    .thenAccept { sender.sendMessage(message) }
                    .exceptionally { error ->
                        plugin.logger.warning("Could not teleport to envoy: $error")
                        null
                    }
            } else {
                sender.teleport(spawn.centeredLocation)
                sender.sendMessage(message)
            }
            return@executes
        }

        sender.sendMessage(
            plugin.langYml.getMessage("envoy-locate-header")
                .withEnvoyPlaceholders(session.category)
        )

        for ((spawnIndex, spawn) in spawns.withIndex()) {
            val number = spawnIndex + 1
            val location = spawn.blockLocation

            val line = plugin.langYml.getMessage("envoy-locate-line", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                .replace("%number%", number.toString())
                .withEnvoyPlaceholders(rarity = spawn.rarity)
                .replace("%world%", location.world?.name ?: "?")
                .replace("%x%", location.blockX.toString())
                .replace("%y%", location.blockY.toString())
                .replace("%z%", location.blockZ.toString())

            val component = TextComponent(*TextComponent.fromLegacyText(StringUtils.format(line)))
            component.clickEvent = ClickEvent(
                ClickEvent.Action.RUN_COMMAND,
                "/ecocrates envoy locate $number"
            )

            sender.spigot().sendMessage(component)
        }
    }
}
