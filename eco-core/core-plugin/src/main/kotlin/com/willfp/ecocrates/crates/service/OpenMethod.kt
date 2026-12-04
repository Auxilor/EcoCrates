package com.willfp.ecocrates.crates.service

import com.willfp.ecocrates.api.crate.OpenMethodType
import org.bukkit.entity.Player
import wiki.ecohub.core.price.Prices
import java.util.Objects

abstract class OpenMethod(
    val type: OpenMethodType
) {
    abstract fun canUseAndNotify(crate: Crate, player: Player): Boolean
    abstract fun useMethod(crate: Crate, player: Player)

    open fun getBulkAmount(crate: Crate, player: Player): Int = 1

    override fun equals(other: Any?): Boolean {
        if (other !is OpenMethod) {
            return false
        }

        return other.type == this.type
    }

    override fun hashCode(): Int = Objects.hashCode(this.type)

    /** The name used in configs and libreforge. */
    val id: String
        get() = type.id

    companion object {
        val PHYSICAL_KEY = object : OpenMethod(OpenMethodType.PHYSICAL_KEY) {
            override fun canUseAndNotify(crate: Crate, player: Player): Boolean {
                val hasKey = crate.hasPhysicalKey(player)
                if (!hasKey) {
                    crate.notify(player, "not-enough-keys")
                }

                return hasKey
            }

            override fun useMethod(crate: Crate, player: Player) {
                crate.usePhysicalKey(player)
            }

            override fun getBulkAmount(crate: Crate, player: Player): Int {
                if (!crate.hasPhysicalKey(player)) {
                    return 0
                }

                return player.inventory.itemInMainHand.amount
            }
        }

        val VIRTUAL_KEY = object : OpenMethod(OpenMethodType.VIRTUAL_KEY) {
            override fun canUseAndNotify(crate: Crate, player: Player): Boolean {
                val hasKey = crate.hasVirtualKey(player)
                if (!hasKey) {
                    crate.notify(player, "not-enough-keys")
                }

                return hasKey
            }

            override fun useMethod(crate: Crate, player: Player) {
                crate.adjustVirtualKeys(player, -1)
            }

            override fun getBulkAmount(crate: Crate, player: Player): Int {
                return crate.getVirtualKeys(player)
            }
        }

        val MONEY = object : OpenMethod(OpenMethodType.MONEY) {
            override fun canUseAndNotify(crate: Crate, player: Player): Boolean {
                val hasAmount = Prices.create(
                    expression = crate.priceToOpen.toString(),
                    priceName = crate.currencyType
                ).canAfford(player)
                if (!hasAmount) {
                    crate.notify(player, "cannot-afford")
                }

                return hasAmount
            }

            override fun useMethod(crate: Crate, player: Player) {
                Prices.create(expression = crate.priceToOpen.toString(), priceName = crate.currencyType).pay(player)
            }
        }

        val OTHER = object : OpenMethod(OpenMethodType.OTHER) {
            override fun canUseAndNotify(crate: Crate, player: Player) = true

            override fun useMethod(crate: Crate, player: Player) {}
        }

        /** The open method for [type]. */
        fun forType(type: OpenMethodType): OpenMethod = when (type) {
            OpenMethodType.PHYSICAL_KEY -> PHYSICAL_KEY
            OpenMethodType.VIRTUAL_KEY -> VIRTUAL_KEY
            OpenMethodType.MONEY -> MONEY
            OpenMethodType.OTHER -> OTHER
        }
    }
}
