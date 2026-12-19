package wiki.ecohub.ecocrates.conversion.integration

import com.badbones69.crazycrates.api.CrazyManager
import com.badbones69.crazycrates.api.objects.Crate
import com.badbones69.crazycrates.api.objects.Prize
import wiki.ecohub.ecocrates.conversion.service.ConversionContext
import wiki.ecohub.ecocrates.conversion.service.ConvertedCrateConfig
import wiki.ecohub.ecocrates.conversion.service.ConvertedRewardConfig
import wiki.ecohub.ecocrates.conversion.service.Converter
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.BuildableConfig
import wiki.ecohub.game.item.toLookupString
import java.io.File

@Suppress("DEPRECATION")
private const val WRAPPED_PREVIEW_ROWS = 3

class CrazyCratesConverter(private val context: ConversionContext) : Converter {
    private val plugin = context.plugin

    override val id = "CrazyCrates"

    override fun convert() {
        val newCrates = CrazyManager.getInstance().crates.map { convertCrate(it) }

        for (crate in newCrates) {
            File(plugin.dataFolder, "${crate.id}.yml").writeText(
                crate.config.toPlaintext()
            )
        }

        plugin.reload()

        val jank = ArrayList(CrazyManager.getInstance().crateLocations)

        jank.forEach { location ->
            CrazyManager.getInstance().removeCrateLocation(location.id)
        }

        for (placed in jank) {
            val crate = context.findCrate(placed.crate.name.lowercase()) ?: continue
            context.placedCrates.setAsCrate(placed.location, crate)
        }
    }

    private fun convertCrate(crate: Crate): ConvertedCrateConfig {
        val result = ConversionHelpers.createEmptyCrate()

        val id = crate.name.lowercase()

        result["name"] = crate.name
        result["preview.title"] = crate.crateInventoryName
        result["key.item"] = crate.key.toLookupString()
        result["key.lore"] = crate.key.itemMeta?.lore
        result["keygui.item"] = "tripwire_hook unbreaking:1 hide_enchants name:\"${crate.name}\""
        result["keygui.lore"] = mutableListOf(
            "<g:#56ab2f>${crate.name}</g:#a8e063>",
            "&fYou have %keys% keys",
            "&fGet more at &astore.example.net"
        )
        result["keygui.shift-left-click-messsage"] = mutableListOf(
            "Buy a ${crate.name}&r key here! &astore.example.net"
        )
        result["placed.hologram.height"] = crate.hologram.height
        result["placed.hologram.frames"] = mutableListOf(
            BuildableConfig()
                .add(path = "tick", obj = 0)
                .add(path = "lines", obj = crate.hologram.messages)
        )
        result["open.broadcasts"] = mutableListOf("%player%&f is opening the ${crate.name}!")
        result["finish.broadcasts"] = mutableListOf("%player%&f won %reward%&f from the ${crate.name}!")

        val newRewards = crate.prizes.mapIndexed { index, prize ->
            val (row, col) = ConversionHelpers.previewSlot(index, rows = WRAPPED_PREVIEW_ROWS)
            convertReward(prize, "${id}_${index + 1}", row, col, result)
        }

        result["rewards"] = newRewards.map { it.id }

        return ConvertedCrateConfig(id, result, newRewards)
    }

    private fun convertReward(
        reward: Prize,
        salt: String,
        row: Int,
        col: Int,
        crateConfig: Config
    ): ConvertedRewardConfig {
        val result = ConversionHelpers.createEmptyReward()

        result["commands"] = reward.commands
        result["items"] = reward.items.map { it.toLookupString() }

        result["weight.actual"] = reward.chance
        result["weight.display"] = reward.chance

        val meta = reward.displayItem.itemMeta

        result["display.name"] = reward.displayItem.itemMeta?.displayName ?: reward.displayItem.type.name
        result["display.item"] = reward.displayItem.toLookupString()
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
