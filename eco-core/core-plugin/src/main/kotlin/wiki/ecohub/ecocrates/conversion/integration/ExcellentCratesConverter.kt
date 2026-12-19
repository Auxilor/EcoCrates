@file:Suppress("DEPRECATION")

package wiki.ecohub.ecocrates.conversion.integration

import wiki.ecohub.ecocrates.conversion.service.ConversionContext
import wiki.ecohub.ecocrates.conversion.service.ConvertedCrateConfig
import wiki.ecohub.ecocrates.conversion.service.ConvertedRewardConfig
import wiki.ecohub.ecocrates.conversion.service.Converter
import org.bukkit.Location
import su.nightexpress.excellentcrates.ExcellentCratesAPI
import su.nightexpress.excellentcrates.api.OpenCostType
import su.nightexpress.excellentcrates.api.crate.ICrate
import su.nightexpress.excellentcrates.api.crate.ICrateReward
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.BuildableConfig
import wiki.ecohub.game.item.toLookupString
import java.io.File

class ExcellentCratesConverter(private val context: ConversionContext) : Converter {
    private val plugin = context.plugin

    override val id = "ExcellentCrates"

    override fun convert() {
        val newCrates = ExcellentCratesAPI.getCrateManager().crates.map { convertCrate(it) }

        for (crate in newCrates) {
            File(plugin.dataFolder, "${crate.id}.yml").writeText(
                crate.config.toPlaintext()
            )
        }

        plugin.reload()

        for (crate in ExcellentCratesAPI.getCrateManager().crates) {
            val jank = mutableListOf<Location>()
            jank.addAll(crate.blockLocations)
            jank.forEach { it1 -> crate.removeBlockLocation(it1) }

            val converted = context.findCrate(crate.id) ?: continue
            jank.forEach { it1 -> context.placedCrates.setAsCrate(it1, converted) }
        }
    }

    private fun convertCrate(crate: ICrate): ConvertedCrateConfig {
        val result = ConversionHelpers.createEmptyCrate()

        val id = crate.id

        result["name"] = crate.name

        if (crate.getOpenCost(OpenCostType.MONEY) > 0.0) {
            result["pay-to-open.enabled"] = true
            result["pay-to-open.price"] = crate.getOpenCost(OpenCostType.MONEY)
        }

        val key = crate.keyIds.firstOrNull()?.let { ExcellentCratesAPI.getKeyManager().getKeyById(it) }

        if (key != null) {
            result["key.item"] = key.item.toLookupString()
            result["key.lore"] = key.item.itemMeta?.lore
        } else {
            result["key.item"] = "tripwire_hook unbreaking:1 hide_enchants name:\"${crate.name} Key\""
            result["key.lore"] = mutableListOf("&fUse this key to open", "&fthe ${crate.name}")
        }

        result["keygui.item"] = crate.item.toLookupString()
        result["keygui.lore"] = crate.item.itemMeta?.lore

        result["placed.hologram.height"] = crate.blockHologramOffsetY
        result["placed.hologram.frames"] = mutableListOf(
            BuildableConfig()
                .add(path = "tick", obj = 0)
                .add(path = "lines", obj = crate.blockHologramText)
        )

        result["preview.title"] = crate.name
        result["open.broadcasts"] = mutableListOf("%player%&f is opening the ${crate.name}!")
        result["finish.broadcasts"] = mutableListOf("%player%&f won %reward%&f from the ${crate.name}!")

        val newRewards = crate.rewards.mapIndexed { index, reward ->
            val (row, col) = ConversionHelpers.previewSlot(index)
            convertReward(reward, "${id}_${index + 1}", row, col, result)
        }

        result["rewards"] = newRewards.map { it.id }

        return ConvertedCrateConfig(id, result, newRewards)
    }

    private fun convertReward(
        reward: ICrateReward,
        salt: String,
        row: Int,
        col: Int,
        crateConfig: Config
    ): ConvertedRewardConfig {
        val result = ConversionHelpers.createEmptyReward()

        result["commands"] = reward.commands.map { command ->
            command.replace(oldValue = "[CONSOLE]", newValue = "")
                .replace(oldValue = "[CONSOLE] ", newValue = "")
                .replace(oldValue = "[PLAYER]", newValue = "")
                .replace(oldValue = "[PLAYER] ", newValue = "")
        }
        result["items"] = reward.items.map { it.toLookupString() }

        result["max-wins"] = reward.winLimitAmount

        result["weight.actual"] = reward.chance
        result["weight.display"] = reward.chance

        val meta = reward.preview.itemMeta

        result["display.name"] = reward.name
        result["display.item"] = reward.preview.toLookupString()
        result["display.lore"] = meta?.lore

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
