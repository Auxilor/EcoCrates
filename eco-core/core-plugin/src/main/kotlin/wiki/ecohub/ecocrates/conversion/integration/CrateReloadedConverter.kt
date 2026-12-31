@file:Suppress("DEPRECATION")

package wiki.ecohub.ecocrates.conversion.integration

import com.hazebyte.crate.api.CrateAPI
import com.hazebyte.crate.api.crate.reward.Reward
import wiki.ecohub.ecocrates.conversion.service.ConversionContext
import wiki.ecohub.ecocrates.conversion.service.ConvertedCrateConfig
import wiki.ecohub.ecocrates.conversion.service.ConvertedRewardConfig
import wiki.ecohub.ecocrates.conversion.service.Converter
import org.bukkit.configuration.file.YamlConfiguration
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.BuildableConfig
import wiki.ecohub.config.section.TransientConfig
import wiki.ecohub.game.item.toLookupString
import java.io.File

private const val KEYGUI_COLUMN = 3
private const val SOUND_VOLUME = 10

class CrateReloadedConverter(private val context: ConversionContext) : Converter {
    private val plugin = context.plugin

    override val id = "CrateReloaded"

    override fun convert() {
        val crateConfig = TransientConfig(
            YamlConfiguration.loadConfiguration(
                CrateAPI.getInstance().dataFolder
                    .resolve("crates")
                    .resolve("crate.yml")
            )
        )

        val newCrates = crateConfig.getKeys(false)
            .map { BuildingCrate(it, crateConfig.getSubsection(it)) }
            .map { convertCrate(it) }

        for (crate in newCrates) {
            File("${plugin.dataFolder}${File.pathSeparator}crates", "${crate.id}.yml").writeText(
                crate.config.toPlaintext()
            )

            for (reward in crate.rewards) {
                File("${plugin.dataFolder}${File.pathSeparator}rewards", "${reward.id}.yml").writeText(
                    reward.config.toPlaintext()
                )
            }
        }

        plugin.reload()

        CrateAPI.getBlockCrateRegistrar().locations.forEach { location ->
            val id = CrateAPI.getBlockCrateRegistrar().getFirstCrate(location).uuid.split(":")[0]
            val crate = context.findCrate(id)
            if (crate != null) {
                CrateAPI.getBlockCrateRegistrar().getCrates(location).toList()
                    .forEach { i1 -> CrateAPI.getBlockCrateRegistrar().removeCrate(location, i1) }
                context.placedCrates.setAsCrate(location, crate)
            }
        }
    }

    private fun convertCrate(buildingCrate: BuildingCrate): ConvertedCrateConfig {
        val id = buildingCrate.id

        val crateConfig = ConversionHelpers.createEmptyCrate()

        crateConfig["name"] = buildingCrate.config.getString("display-name")

        val roll = context.rolls[buildingCrate.config.getString("animation").lowercase()]

        crateConfig["roll"] = roll?.id ?: "csgo"

        val frame = BuildableConfig()
            .add(path = "tick", obj = 0)
            .add(path = "lines", obj = buildingCrate.config.getStrings("holographic"))

        crateConfig["placed.hologram.frames"] = listOf(frame)

        val crateToConvert = CrateAPI.getCrateRegistrar().getCrate(id)

        crateConfig["pay-to-open.enabled"] = crateToConvert.isBuyable
        crateConfig["pay-to-open.price"] = crateToConvert.cost

        val name = crateConfig.getString("name")
        crateConfig["key"] = keyConfig(name)
        crateConfig["keygui"] = keyGuiConfig(name)
        crateConfig["open"] = openConfig(name)
        crateConfig["finish"] = finishConfig(name)

        val newRewards = crateToConvert.rewards.mapIndexed { index, reward ->
            val (row, col) = ConversionHelpers.previewSlot(index)
            convertReward(reward, "${id}_${index + 1}", row, col, crateConfig)
        }

        crateConfig["rewards"] = newRewards.map { it.id }

        return ConvertedCrateConfig(id, crateConfig, newRewards)
    }

    private fun keyConfig(name: String): Config = BuildableConfig()
        .add(path = "item", obj = "tripwire_hook unbreaking:1 hide_enchants name:\"$name Key\"")
        .add(path = "lore", obj = listOf("&fUse this key to open", "&fthe $name"))

    private fun keyGuiConfig(name: String): Config = BuildableConfig()
        .add(path = "enabled", obj = true)
        .add(path = "item", obj = "tripwire_hook unbreaking:1 hide_enchants name:\"$name\"")
        .add(path = "lore", obj = listOf(name, "&fYou have %keys% keys", "&fGet more at &astore.example.net"))
        .add(path = "row", obj = 2)
        .add(path = "column", obj = KEYGUI_COLUMN)
        .add(path = "right-click-previews", obj = true)
        .add(path = "left-click-opens", obj = true)
        .add(path = "shift-left-click-messsage", obj = listOf("Buy a $name key here! &astore.example.net"))

    private fun openConfig(name: String): Config = BuildableConfig()
        .add(path = "messages", obj = listOf("Good luck!"))
        .add(path = "broadcasts", obj = listOf("%player%&f is opening the $name!"))
        .add(path = "commands", obj = emptyList<String>())
        .add(path = "sounds", obj = listOf(sound("entity_villager_yes")))

    private fun finishConfig(name: String): Config = BuildableConfig()
        .add(path = "messages", obj = listOf("You won %reward%&f!"))
        .add(path = "broadcasts", obj = listOf("%player%&f won %reward%&f from the $name!"))
        .add(path = "commands", obj = emptyList<String>())
        .add(
            path = "fireworks",
            obj = listOf(
                BuildableConfig()
                    .add(path = "power", obj = 2)
                    .add(path = "type", obj = "ball_large")
                    .add(path = "colors", obj = listOf("ffffff"))
                    .add(path = "fade-colors", obj = listOf("ffffff"))
                    .add(path = "trail", obj = true)
                    .add(path = "flicker", obj = true)
            )
        )
        .add(path = "sounds", obj = listOf(sound("entity_generic_explode")))

    private fun sound(sound: String): Config = BuildableConfig()
        .add(path = "sound", obj = sound)
        .add(path = "volume", obj = SOUND_VOLUME)
        .add(path = "pitch", obj = 1)

    @Suppress("DEPRECATION")
    private fun convertReward(
        reward: Reward,
        salt: String,
        row: Int,
        col: Int,
        crateConfig: Config
    ): ConvertedRewardConfig {
        val resultConfig = ConversionHelpers.createEmptyReward()

        resultConfig["commands"] = reward.commands.map { command ->
            command.replace(oldValue = "/", newValue = "")
                .replace(oldValue = "{player}", newValue = "%player%")
        }

        resultConfig["items"] = reward.items.map { it.toLookupString() }

        val messages = reward.messages.values.flatMap { it.toList() }

        resultConfig["messages"] = messages.map { it.replace(oldValue = "{player}", newValue = "%player%") }
        resultConfig["weight.display"] = reward.chance
        resultConfig["weight.actual"] = reward.chance
        resultConfig["display.name"] = reward.displayItem.itemMeta?.displayName
        resultConfig["display.item"] = reward.displayItem.toLookupString()
        resultConfig["display.lore"] = reward.displayItem.itemMeta?.lore

        val rewards = crateConfig.getSubsections("preview.rewards").toMutableList()
        rewards.add(
            BuildableConfig()
                .add(path = "id", obj = salt)
                .add(path = "row", obj = row)
                .add(path = "column", obj = col)
        )
        crateConfig["preview.rewards"] = rewards

        return ConvertedRewardConfig(salt, resultConfig)
    }

    private data class BuildingCrate(val id: String, val config: Config)
}
