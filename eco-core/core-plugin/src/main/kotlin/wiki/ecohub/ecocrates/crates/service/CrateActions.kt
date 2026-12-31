package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.crates.service.open.OpenContext
import wiki.ecohub.ecocrates.crates.service.open.OpenPick
import org.bukkit.Location
import org.bukkit.entity.Player

/** Opens the placed crate at [location] for [player], pushing them away if they can't pay or afford it. */
fun Crate.openPlaced(player: Player, location: Location, method: OpenMethod) {
    services.placedOpener.openPlaced(this, player, location, method)
}

/** Like [openPlaced], but opens every key the player has (shift-right-click-open-all). */
fun Crate.openPlacedAll(player: Player, location: Location, method: OpenMethod) {
    services.placedOpener.openPlacedAll(this, player, location, method)
}

/** Opens every key [player] can pay for via [method] in one go. */
fun Crate.openAllWithMethod(player: Player, method: OpenMethod, location: Location? = null) {
    services.opener.openAllWithMethod(this, player, method, location)
}

/** The display string of the pay-to-open price for [player]. */
fun Crate.getPriceToOpenDisplay(player: Player): String = definition.access.payToOpen.display(player)

/** Gives one pick of an open, or queues it if [player] is offline. */
internal fun Crate.deliver(player: Player, pick: OpenPick, amount: Int) {
    services.rewarding.deliver(this, player, PickDelivery(pick, amount, location = null, runFinishEffects = true))
}

/** Sends [player] the lang message at [key] with `%crate%` filled in. */
internal fun Crate.notify(player: Player, key: String) {
    player.sendMessage(services.lang(key).replace(oldValue = "%crate%", newValue = name))
}

/** Hides the placed crate of [context] from [player] while a roll plays, if this crate's roll asks for it. */
internal fun Crate.hidePlacedCrate(player: Player, context: OpenContext) {
    if (definition.placement.hidesPlacedCrate) {
        context.placedCrate?.hideFrom(player)
    }
}

/** Shows the placed crate of [context] to [player] again once a roll ends. */
internal fun Crate.showPlacedCrate(player: Player, context: OpenContext) {
    if (definition.placement.hidesPlacedCrate) {
        context.placedCrate?.showTo(player)
    }
}
