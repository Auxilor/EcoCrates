package wiki.ecohub.ecocrates.rewards.integration

import wiki.ecohub.ecocrates.rewards.model.MultiRewardSettings
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin

/** Reads a source's `multi-reward` section, falling back to the one in config.yml key by key. */
class MultiRewardSettingsReader(private val plugin: EcoPlugin) {
    fun read(config: Config?): MultiRewardSettings = MultiRewardSettings.resolve(
        local = { key -> config?.get("$SECTION.$key")?.toString() },
        global = { key -> plugin.configYml["$SECTION.$key"]?.toString() }
    )

    private companion object {
        const val SECTION = "multi-reward"
    }
}
