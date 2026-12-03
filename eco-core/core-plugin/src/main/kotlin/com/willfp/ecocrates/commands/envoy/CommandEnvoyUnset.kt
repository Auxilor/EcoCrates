package com.willfp.ecocrates.commands.envoy

import com.willfp.ecocrates.envoy.Envoys
import com.willfp.ecocrates.envoy.spawn.EnvoyPoints
import com.willfp.ecocrates.envoy.withEnvoyPlaceholders
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/** `/ecocrates envoy unset <category> <number>` - removes a previously set envoy spawn point. */
internal fun CommandBuilder<CommandSender>.envoyUnsetCommand() = subcommand(
    name = "unset",
    permission = "ecocrates.command.envoy.set"
) {
    executes {
        val category = argument(0, "must-specify-envoy", "invalid-envoy") { Envoys[it] }
        val number = args.getOrNull(1)?.toIntOrNull() ?: fail("must-specify-point")

        if (!EnvoyPoints.remove(category.id, number)) {
            fail("envoy-point-not-found")
        }

        sender.sendMessage(
            plugin.langYml.getMessage("envoy-point-unset")
                .replace("%number%", number.toString())
                .withEnvoyPlaceholders(category)
        )
    }

    completes {
        when (args.size) {
            1 -> Envoys.values().map { it.id }
            2 -> Envoys[args[0]]?.let { category -> EnvoyPoints.get(category.id).keys.map { it.toString() } }.orEmpty()
            else -> emptyList()
        }
    }
}
