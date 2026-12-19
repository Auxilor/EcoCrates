package wiki.ecohub.ecocrates.crates.service.open

/** Offers the player a reroll once a roll ends, then hands the choice back to the session. */
interface RerollOffers {
    /** Offers a reroll of the single [pick]. */
    fun offer(session: OpenSession, pick: OpenPick)

    /** Offers a reroll of any of [picks], shown together after a multi-reward roll. */
    fun offerAll(session: OpenSession, picks: List<OpenPick>)
}
