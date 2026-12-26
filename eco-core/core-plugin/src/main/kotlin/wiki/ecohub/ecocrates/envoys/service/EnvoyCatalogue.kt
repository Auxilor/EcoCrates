package wiki.ecohub.ecocrates.envoys.service

import wiki.ecohub.ecocrates.api.envoy.EnvoyItemType
import wiki.ecohub.ecocrates.api.envoy.EnvoyPointsManager
import wiki.ecohub.ecocrates.api.envoy.EnvoysManager
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.ecocrates.api.envoy.EnvoyCategory as EnvoyCategoryApi

/** The API view of the loaded envoys, the running envoy and its spawn points. */
class EnvoyCatalogue(
    private val find: (String) -> EnvoyCategory?,
    private val all: () -> Collection<EnvoyCategory>,
    private val sessions: EnvoySessions,
    private val tools: EnvoyTools
) : EnvoysManager {
    override val points: EnvoyPointsManager = EnvoyPointCatalogue(tools.points)

    override fun getCategories(): Collection<EnvoyCategoryApi> = all()

    override fun getCategory(id: String): EnvoyCategoryApi? = find(id)

    override fun getActive(): EnvoyCategoryApi? = sessions.active?.category

    override fun getRemainingCrates(): Int = sessions.remaining()

    override fun getTicksUntilStart(category: EnvoyCategoryApi): Int? =
        find(category.id)?.let { sessions.timers.ticksUntilStart(it) }

    override fun getCollected(player: OfflinePlayer): Int = sessions.active?.collectionsFor(player) ?: 0

    override fun start(category: EnvoyCategoryApi, onResult: (Boolean) -> Unit) {
        val loaded = find(category.id)

        if (loaded == null || sessions.isActive()) {
            onResult(false)
        } else {
            sessions.start(loaded, onResult)
        }
    }

    override fun end() {
        sessions.end()
    }

    override fun giveItem(player: Player, category: EnvoyCategoryApi, type: EnvoyItemType, amount: Int): Boolean =
        find(category.id)?.let { tools.items.give(player, it, type, amount) } == true
}

/** The envoy services the API uses besides sessions. */
class EnvoyTools(
    val points: EnvoyPoints,
    val items: EnvoyItems
)
