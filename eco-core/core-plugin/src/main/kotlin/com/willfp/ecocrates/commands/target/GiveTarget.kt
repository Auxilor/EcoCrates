package com.willfp.ecocrates.commands.target

import com.willfp.ecocrates.commands.CommandServices
import com.willfp.ecocrates.core.item.InventoryTake
import com.willfp.ecocrates.core.persistence.addPending
import com.willfp.ecocrates.envoys.service.EnvoyItemType
import com.willfp.ecocrates.envoys.ui.withEnvoyPlaceholders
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
        val key = services.keys.find(id) ?: return false

        if (variant != "physical") {
            key.adjustVirtualKeys(player, amount)
            return true
        }

        val online = player.player ?: return false

        online.giveOrDrop(List(amount) { key.createItem(online) })

        return true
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
        val key = services.keys.find(id) ?: return false

        if (variant == "physical") {
            return InventoryTake.takeAllOrNothing(player, amount) { key.matches(it) }
        }

        if (key.getVirtualKeys(player) < amount) {
            return false
        }

        key.adjustVirtualKeys(player, -amount)
        return true
    }
}

class EnvoyTarget(private val services: CommandServices) : GiveTarget {
    override val type = TargetType.ENVOY

    override fun ids() = services.envoys.all().map { it.id }

    override fun validationError(id: String, variant: String?): String? {
        val category = services.envoys.find(id) ?: return services.plugin.langYml.getMessage("invalid-envoy")

        val itemType = EnvoyItemType.fromToken(variant)
            ?: return services.plugin.langYml.getMessage("invalid-variant")
                .replace(oldValue = "%variants%", newValue = type.variants.joinToString(", "))

        if (services.envoyItems.itemFor(category, itemType) == null) {
            return services.plugin.langYml.getMessage("envoy-item-not-enabled").withEnvoyPlaceholders(category)
        }

        return null
    }

    override fun displayName(id: String, variant: String?): String {
        val category = services.envoys.find(id) ?: return id
        val itemType = EnvoyItemType.fromToken(variant) ?: return id

        return services.envoyItems.itemFor(category, itemType)?.itemMeta
            ?.takeIf { it.hasDisplayName() }
            ?.displayName
            ?: itemType.token
    }

    override fun give(player: OfflinePlayer, id: String, variant: String?, amount: Int): Boolean {
        val online = player.player ?: return false
        val category = services.envoys.find(id) ?: return false
        val itemType = EnvoyItemType.fromToken(variant) ?: return false

        return services.envoyItems.give(online, category, itemType, amount)
    }

    override fun queue(player: OfflinePlayer, id: String, variant: String?, amount: Int) {
        val category = services.envoys.find(id) ?: return
        val itemType = EnvoyItemType.fromToken(variant) ?: return

        services.envoyItems.adjustToGet(player, category, itemType, amount)
    }

    override fun take(player: Player, id: String, variant: String?, amount: Int): Boolean {
        val category = services.envoys.find(id) ?: return false
        val itemType = EnvoyItemType.fromToken(variant) ?: return false

        return services.envoyItems.take(player, category, itemType, amount)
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
        val online = player.player ?: return false
        val pouch = services.pouches.find(id) ?: return false

        pouch.item.give(online, amount)
        return true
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
