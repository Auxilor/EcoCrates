package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.crates.service.open.OpeningPlayers
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrate
import wiki.ecohub.ecocrates.crates.ui.PayToOpenConfirmMenu
import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Opens placed crates when clicked: pushes away a player who can't pay or open, and asks for
 * confirmation before paying to open.
 */
class PlacedCrateOpener(
    private val plugin: EcoPlugin,
    private val opener: CrateOpener,
    private val placedCrateAt: (Location) -> PlacedCrate?,
    private val payConfirm: PayToOpenConfirmMenu,
    private val openingPlayers: OpeningPlayers
) {
    fun openPlaced(crate: Crate, player: Player, location: Location, method: OpenMethod) {
        val nicerLocation = location.block.location.add(0.5, 1.5, 0.5)

        if (!canEnterPlaced(crate, player, method, nicerLocation)) {
            pushAwayFromCrate(player, nicerLocation)
            return
        }

        val blockLocation = location.block.location
        val placedCrate = placedCrateAt(blockLocation)
        val target = OpenTarget(nicerLocation, placedCrate)

        if (needsPaymentConfirm(crate, player, method)) {
            payConfirm.open(crate, player) {
                if (placedCrateAt(blockLocation) === placedCrate) {
                    opener.openWithMethod(crate, player, method, target)
                }
            }
        } else {
            opener.openWithMethod(crate, player, method, target)
        }
    }

    fun openPlacedAll(crate: Crate, player: Player, location: Location, method: OpenMethod) {
        val nicerLocation = location.block.location.add(0.5, 1.5, 0.5)

        if (canEnterPlaced(crate, player, method, nicerLocation)) {
            opener.openAllWithMethod(crate, player, method, nicerLocation)
        } else {
            pushAwayFromCrate(player, nicerLocation)
        }
    }

    private fun canEnterPlaced(crate: Crate, player: Player, method: OpenMethod, location: Location): Boolean =
        opener.canOpenAndNotify(crate, player, method)
            && (!player.hasPermission(crate.permission) || opener.meetsOpenConditions(crate, player, location))

    private fun needsPaymentConfirm(crate: Crate, player: Player, method: OpenMethod) = method == OpenMethod.MONEY
        && crate.canPayToOpen
        && plugin.configYml.getBool("pay-to-open-confirm.enabled")
        && player.hasPermission(crate.permission)
        && !openingPlayers.isOpening(player)
        && !crate.hasRanOutOfRewards(player)

    private fun pushAwayFromCrate(player: Player, nicerLocation: Location) {
        player.velocity = player.location.clone().subtract(nicerLocation.toVector())
            .toVector()
            .normalize()
            .add(Vector(0.0, 1.0, 0.0))
            .multiply(plugin.configYml.getDouble("no-key-velocity"))
    }
}
