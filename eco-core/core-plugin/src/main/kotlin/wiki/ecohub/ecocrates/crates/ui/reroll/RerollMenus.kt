package wiki.ecohub.ecocrates.crates.ui.reroll

import wiki.ecohub.ecocrates.crates.service.open.OpenPick
import wiki.ecohub.ecocrates.crates.service.open.OpenSession
import wiki.ecohub.ecocrates.crates.service.open.RerollOffers

/** Offers rerolls through the single-pick and multi-pick reroll menus in config.yml `reroll`. */
class RerollMenus(
    private val single: ReRollMenu,
    private val multi: MultiReRollMenu
) : RerollOffers {
    override fun offer(session: OpenSession, pick: OpenPick) {
        single.open(session, pick)
    }

    override fun offerAll(session: OpenSession, picks: List<OpenPick>) {
        multi.open(session, picks)
    }
}
