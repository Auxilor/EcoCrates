package wiki.ecohub.ecocrates.commands.target

import wiki.ecohub.ecocrates.commands.CommandServices
import wiki.ecohub.ecocrates.core.item.InventoryTake
import wiki.ecohub.ecocrates.core.persistence.addPending
import wiki.ecohub.ecocrates.envoys.service.envoyItemType
import wiki.ecohub.ecocrates.envoys.ui.withEnvoyPlaceholders
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.entity.player.profile

/** Something the give/giveall/giveoffline/take commands can hand out or remove. */
interface GiveTarget {
    val type: TargetType

    fun ids(): List<String>

    /** A ready-to-send error if [id] or [variant] can't be used, or null if they're fine. */
    fun validationError(id: String, variant: String?): String?

    fun displayName(id: String, variant: String?): String

    /** @return false if this needs the player online and they aren't. */
    fun give(player: OfflinePlayer, id: String, variant: String?, amount: Int): Boolean

    /** Gives to a player who may be offline, queueing physical items for when they join. */
    fun queue(player: OfflinePlayer, id: String, variant: String?, amount: Int)

    /** All-or-nothing. @return false if the player didn't have enough. */
    fun take(player: Player, id: String, variant: String?, amount: Int): Boolean
}

class KeyTarget(private val services: CommandServices) : GiveTarget {
    override val type = TargetType.KEY

    override fun ids() = services.keys.all().map { it.id }

    override fun validationError(id: String, variant: String?): String? =
        if (services.keys.find(id) == null) services.plugin.langYml.getMessage("invalid-key") else null

    override fun displayName(id: String, variant: String?): String =
        services.keys.find(id)?.displayName ?: id

    override fun give(player: OfflinePlayer, id: String, variant: String?, amount: Int): Boolean {
        val key = services.keys.find(id)
        val online = player.player

        return when {
            key == null -> {
                false
            }

            variant != "physical" -> {
                key.adjustVirtualKeys(player, amount)
                true
            }

            online == null -> {
                false
            }

            else -> {
                online.giveOrDrop(List(amount) { key.createItem(online) })
                true
            }
        }
    }

    override fun queue(player: OfflinePlayer, id: String, variant: String?, amount: Int) {
        val key = services.keys.find(id) ?: return

        if (variant == "physical") {
            player.profile.addPending(key.toGetKey, amount)
        } else {
            key.adjustVirtualKeys(player, amount)
        }
    }

    override fun take(player: Player, id: String, variant: String?, amount: Int): Boolean {
        val key = services.keys.find(id)

        return when {
            key == null -> {
                false
            }

            variant == "physical" -> {
                InventoryTake.takeAllOrNothing(player, amount) { key.matches(it) }
            }

            key.getVirtualKeys(player) < amount -> {
                false
            }

            else -> {
                key.adjustVirtualKeys(player, -amount)
                true
            }
        }
    }
}

class EnvoyTarget(private val services: CommandServices) : GiveTarget {
    override val type = TargetType.ENVOY

    override fun ids() = services.envoys.all().map { it.id }

    override fun validationError(id: String, variant: String?): String? {
        val lang = services.plugin.langYml
        val category = services.envoys.find(id)
        val itemType = envoyItemType(variant)

        return when {
            category == null -> {
                lang.getMessage("invalid-envoy")
            }

            itemType == null -> {
                lang.getMessage("invalid-variant")
                    .replace(oldValue = "%variants%", newValue = type.variants.joinToString(", "))
            }

            services.envoyItems.itemFor(category, itemType) == null -> {
                lang.getMessage("envoy-item-not-enabled").withEnvoyPlaceholders(category)
            }

            else -> {
                null
            }
        }
    }

    override fun displayName(id: String, variant: String?): String {
        val category = services.envoys.find(id)
        val itemType = envoyItemType(variant)
        val item = if (category != null && itemType != null) services.envoyItems.itemFor(category, itemType) else null
        val itemName = item?.itemMeta
            ?.takeIf { it.hasDisplayName() }
            ?.displayName

        return if (category == null || itemType == null) id else itemName ?: itemType.token
    }

    override fun give(player: OfflinePlayer, id: String, variant: String?, amount: Int): Boolean {
        val online = player.player
        val category = services.envoys.find(id)
        val itemType = envoyItemType(variant)

        return online != null &&
            category != null &&
            itemType != null &&
            services.envoyItems.give(online, category, itemType, amount)
    }

    override fun queue(player: OfflinePlayer, id: String, variant: String?, amount: Int) {
        val category = services.envoys.find(id) ?: return
        val itemType = envoyItemType(variant) ?: return

        services.envoyItems.adjustToGet(player, category, itemType, amount)
    }

    override fun take(player: Player, id: String, variant: String?, amount: Int): Boolean {
        val category = services.envoys.find(id)
        val itemType = envoyItemType(variant)

        return category != null && itemType != null && services.envoyItems.take(player, category, itemType, amount)
    }
}

class PouchTarget(private val services: CommandServices) : GiveTarget {
    override val type = TargetType.POUCH

    override fun ids() = services.pouches.all().map { it.id }

    override fun validationError(id: String, variant: String?): String? =
        if (services.pouches.find(id) == null) services.plugin.langYml.getMessage("invalid-pouch") else null

    override fun displayName(id: String, variant: String?): String =
        services.pouches.find(id)?.run { item.displayName } ?: id

    override fun give(player: OfflinePlayer, id: String, variant: String?, amount: Int): Boolean {
        val online = player.player
        val pouch = services.pouches.find(id)

        if (online != null && pouch != null) {
            pouch.item.give(online, amount)
        }

        return online != null && pouch != null
    }

    override fun queue(player: OfflinePlayer, id: String, variant: String?, amount: Int) {
        services.pouches.find(id)?.run { item.adjustToGet(player, amount) }
    }

    override fun take(player: Player, id: String, variant: String?, amount: Int): Boolean =
        services.pouches.find(id)?.run { item.take(player, amount) } == true
}

class GiveTargets(services: CommandServices) {
    private val keyTarget = KeyTarget(services)

    private val envoyTarget = EnvoyTarget(services)

    private val pouchTarget = PouchTarget(services)

    fun forType(type: TargetType): GiveTarget? = when (type) {
        TargetType.KEY -> keyTarget
        TargetType.ENVOY -> envoyTarget
        TargetType.POUCH -> pouchTarget
        TargetType.CRATE -> null
    }

    companion object {
        /** The types give, giveall, giveoffline and take accept. */
        val giveTypes = setOf(TargetType.KEY, TargetType.ENVOY, TargetType.POUCH)
    }
}
