package wiki.ecohub.ecocrates.crates.service

import wiki.ecohub.ecocrates.api.crate.CratesManager
import wiki.ecohub.ecocrates.api.crate.OpenMethodType
import org.bukkit.Location
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.ecocrates.api.crate.Crate as CrateApi

/** The API view of the loaded crates, opening them through the same paths as the commands. */
class CrateCatalogue(
    private val all: () -> Collection<Crate>,
    private val find: (String) -> Crate?,
    private val opener: CrateOpener
) : CratesManager {
    override fun getCrates(): Collection<CrateApi> = all()

    override fun getCrate(id: String): CrateApi? = find(id)

    override fun open(player: Player, crate: CrateApi, method: OpenMethodType) {
        find(crate.id)?.openWithMethod(player, OpenMethod.forType(method))
    }

    override fun forceOpen(player: Player, crate: CrateApi): Boolean =
        find(crate.id)?.open(player, OpenMethod.OTHER) == true

    override fun openAll(player: Player, crate: CrateApi, method: OpenMethodType, location: Location?) {
        find(crate.id)?.openAllWithMethod(player, OpenMethod.forType(method), location)
    }

    override fun preview(player: Player, crate: CrateApi) {
        find(crate.id)?.previewForPlayer(player)
    }

    override fun getOpens(player: OfflinePlayer, crate: CrateApi): Int = find(crate.id)?.getOpens(player) ?: 0

    override fun getLastWinner(crate: CrateApi): OfflinePlayer? = find(crate.id)?.lastWinner

    override fun getLastRewardId(crate: CrateApi): String? = find(crate.id)?.lastReward?.id

    override fun isOpening(player: Player): Boolean = opener.isBusy(player)
}
