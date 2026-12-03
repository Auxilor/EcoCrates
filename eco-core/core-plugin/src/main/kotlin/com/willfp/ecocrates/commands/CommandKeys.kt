package com.willfp.ecocrates.commands

import com.willfp.ecocrates.crate.KeyGUI
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.keysCommand() = playerSubcommand(
    name = "keys",
    permission = "ecocrates.command.keys"
) {
    executes {
        KeyGUI.open(sender)
    }
}
