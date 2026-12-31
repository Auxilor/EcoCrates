@file:Suppress("DEPRECATION")

package wiki.ecohub.ecocrates.conversion.integration

import wiki.ecohub.ecocrates.conversion.service.ConversionContext
import wiki.ecohub.ecocrates.conversion.service.ConvertedCrateConfig
import wiki.ecohub.ecocrates.conversion.service.ConvertedRewardConfig
import wiki.ecohub.ecocrates.conversion.service.Converter
import me.PM2.customcrates.crates.Crate
import me.PM2.customcrates.crates.PlacedCrate
import me.PM2.customcrates.crates.options.rewards.Reward
import org.bukkit.Location
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.BuildableConfig
import wiki.ecohub.game.item.toLookupString
import java.io.File
import wiki.ecohub.ecocrates.crates.service.Crate as EcoCrate

private const val WRAPPED_PREVIEW_ROWS = 3

class SpecializedCratesConverter(private val context: ConversionContext) : Converter {
    private val plugin = context.plugin

    override val id: String = "SpecializedCrates"

    override fun convert() {
        val newCrates = Crate.getLoadedCrates().map { convertCrate(it.value) }

        for (crate in newCrates) {
            File(plugin.dataFolder, "${crate.id}.yml").writeText(
                crate.config.toPlaintext()
            )
        }

        plugin.reload()

        val pCrates = PlacedCrate.getPlacedCrates()
            .mapNotNull { (location, placed) ->
                context.findCrate(placed.crate.name.lowercase())?.let { PCrate(location, it) }
            }

        val toDelete = ArrayList(PlacedCrate.getPlacedCrates().values)

        toDelete.forEach { it.delete() }

        pCrates.forEach {
            context.placedCrates.setAsCrate(it.location, it.crate)
        }
    }

    private data class PCrate(val location: Location, val crate: EcoCrate)

    private fun convertCrate(crate: Crate): ConvertedCrateConfig {
        val result = ConversionHelpers.createEmptyCrate()

        val id = crate.name.lowercase()

        result["name"] = crate.name
        result["preview.title"] = crate.settings.crateInventoryName
        val keyItem = crate.settings.keyItemHandler.item
        result["key.item"] = keyItem.stack.toLookupString()
        result["key.lore"] = keyItem.lore
        result["keygui.item"] = "tripwire_hook unbreaking:1 hide_enchants name:\"${crate.name}\""
        result["keygui.lore"] = mutableListOf(
            "<g:#56ab2f>${crate.name}</g:#a8e063>",
            "&fYou have %keys% keys",
            "&fGet more at &astore.example.net"
        )
        result["keygui.shift-left-click-messsage"] = mutableListOf(
            "Buy a ${crate.name}&r key here! &astore.example.net"
        )
        result["placed.hologram.height"] = crate.settings.hologramOffset
        result["placed.hologram.frames"] = mutableListOf(
            BuildableConfig()
                .add(path = "tick", obj = 0)
                .add(path = "lines", obj = crate.settings.hologram.lines)
        )
        result["open.broadcasts"] = mutableListOf("%player%&f is opening the ${crate.name}!")
        result["finish.broadcasts"] = mutableListOf("%player%&f won %reward%&f from the ${crate.name}!")

        val crateRewards = crate.settings.reward?.crateRewards.orEmpty()
        val newRewards = crateRewards.mapIndexed { index, reward ->
            val (row, col) = ConversionHelpers.previewSlot(index, rows = WRAPPED_PREVIEW_ROWS)
            convertReward(reward, "${id}_${index + 1}", row, col, result)
        }

        if (crate.settings.reward != null) {
            result["rewards"] = newRewards.map { it.id }
        }

        return ConvertedCrateConfig(id, result, newRewards)
    }

    private fun convertReward(
        reward: Reward,
        salt: String,
        row: Int,
        col: Int,
        crateConfig: Config
    ): ConvertedRewardConfig {
        val result = ConversionHelpers.createEmptyReward()

        result["commands"] = reward.commands.map { it.replace(oldValue = "{name}", newValue = "%player%") }
        if (reward.isGiveDisplayItem) {
            val item = reward.displayBuilder.stack
            val meta = item.itemMeta!!
            meta.lore = if (reward.isGiveDisplayItemLore) {
                reward.displayBuilder.lore
            } else {
                mutableListOf()
            }
            meta.setDisplayName(reward.displayBuilder.getDisplayName(true))
            result["items"] = mutableListOf(item.toLookupString())
        }

        result["weight.actual"] = reward.chance
        result["weight.display"] = reward.chance

        result["display.name"] = reward.displayBuilder.getDisplayName(false)
        result["display.item"] = reward.displayBuilder.stack.toLookupString()
        result["display.lore"] = reward.displayBuilder.lore

        val rewards = crateConfig.getSubsections("preview.rewards").toMutableList()
        rewards.add(
            BuildableConfig()
                .add(path = "id", obj = salt)
                .add(path = "row", obj = row)
                .add(path = "column", obj = col)
        )
        crateConfig["preview.rewards"] = rewards

        return ConvertedRewardConfig(salt, result)
    }
}
