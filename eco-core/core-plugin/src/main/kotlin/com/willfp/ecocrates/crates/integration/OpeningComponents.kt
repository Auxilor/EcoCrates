package com.willfp.ecocrates.crates.integration

import com.willfp.ecocrates.crates.service.CrateOpenState
import com.willfp.ecocrates.crates.service.open.ActiveRolls
import com.willfp.ecocrates.crates.service.open.OpenServices
import com.willfp.ecocrates.crates.service.open.OpenSessions
import com.willfp.ecocrates.crates.service.open.OpeningPlayers
import com.willfp.ecocrates.crates.service.placed.CrateDisplayItems
import com.willfp.ecocrates.crates.service.roll.RollEnvironment
import com.willfp.ecocrates.crates.service.roll.RollItems
import com.willfp.ecocrates.crates.service.roll.RollSession
import com.willfp.ecocrates.crates.ui.reroll.MultiReRollMenu
import com.willfp.ecocrates.crates.ui.reroll.ReRollMenu
import com.willfp.ecocrates.crates.ui.reroll.RerollMenus
import com.willfp.ecocrates.rewards.service.PendingRewards
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin

/** The open sessions and roll machinery that crates and pouches share, built once by the composition root. */
class OpeningComponents(
    plugin: EcoPlugin,
    pendingRewards: PendingRewards
) {
    val openingPlayers: OpeningPlayers = OpeningPlayers()

    private val sessions = OpenSessions(plugin)

    val activeRolls: ActiveRolls = ActiveRolls(plugin, sessions)

    val rollItems: RollItems = RollItems(plugin)

    val displayItems: CrateDisplayItems = CrateDisplayItems(plugin)

    val state: CrateOpenState = CrateOpenState(
        openingPlayers = openingPlayers,
        sessions = sessions,
        openServices = OpenServices(
            plugin = plugin,
            sessions = sessions,
            rollSession = RollSession(plugin, activeRolls, sessions, openingPlayers, pendingRewards),
            rerollOffers = RerollMenus(ReRollMenu(plugin), MultiReRollMenu(plugin)),
            pendingRewards = pendingRewards
        ),
        rollEnvironment = RollEnvironment(plugin, rollItems, openingPlayers)
    )

    fun listeners(): List<Listener> = listOf(
        OpeningQuitListener(openingPlayers),
        RollItemListener(rollItems, displayItems)
    )
}
