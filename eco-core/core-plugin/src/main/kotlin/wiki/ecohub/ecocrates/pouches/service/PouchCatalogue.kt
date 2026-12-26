package wiki.ecohub.ecocrates.pouches.service

import wiki.ecohub.ecocrates.api.pouch.PouchesManager
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.ecocrates.api.pouch.Pouch as PouchApi

/** The API view of the loaded pouches, giving, taking and opening them like the commands and items do. */
class PouchCatalogue(
    private val all: () -> Collection<Pouch>,
    private val find: (String) -> Pouch?,
    private val itemTag: PouchItemTag
) : PouchesManager {
    override fun getPouches(): Collection<PouchApi> = all()

    override fun getPouch(id: String): PouchApi? = find(id)

    override fun getOpens(player: OfflinePlayer, pouch: PouchApi): Int = find(pouch.id)?.getOpens(player) ?: 0

    override fun give(player: Player, pouch: PouchApi, amount: Int) {
        find(pouch.id)?.run { item.give(player, amount) }
    }

    override fun queue(player: OfflinePlayer, pouch: PouchApi, amount: Int) {
        find(pouch.id)?.run { item.adjustToGet(player, amount) }
    }

    override fun take(player: Player, pouch: PouchApi, amount: Int): Boolean =
        find(pouch.id)?.run { item.take(player, amount) } == true

    override fun openHeld(player: Player) {
        val held = player.inventory.itemInMainHand
        itemTag.read(held)?.let(find)?.open(player, held)
    }

    override fun preview(player: Player, pouch: PouchApi) {
        find(pouch.id)?.previewForPlayer(player)
    }
}
