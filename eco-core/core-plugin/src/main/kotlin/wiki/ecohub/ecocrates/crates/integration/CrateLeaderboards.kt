package wiki.ecohub.ecocrates.crates.integration

import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboards
import wiki.ecohub.modules.leaderboards.placeholder.registerCategoryTopPlaceholders
import wiki.ecohub.modules.leaderboards.placeholder.registerStandardPlaceholders
import wiki.ecohub.ui.text.formatEco

/** The per-crate opens leaderboards and their placeholders. */
class CrateLeaderboards(
    private val plugin: EcoPlugin,
    private val crates: () -> Collection<Crate>,
    private val findCrate: (String) -> Crate?
) {
    /** Registers `%ecocrates_top_opens_<crate>_<n>%`, once on enable. */
    fun registerTopPlaceholders() {
        registerCategoryTopPlaceholders(
            plugin,
            plugin.langYml.getString("top.empty-position").formatEco(),
            listOf("opens")
        ) { findCrate(it)?.leaderboard }
    }

    /** Registers every crate's leaderboard again, after a reload has loaded the crates. */
    fun reload() {
        Leaderboards.unregisterAll(plugin)

        crates().forEach { register(it) }
    }

    private fun register(crate: Crate) {
        if (!plugin.configYml.getBool("leaderboard.enabled")) {
            crate.leaderboard = null
            return
        }

        val board = Leaderboards.ofKey(plugin, "${crate.id}_leaderboard", crate.definition.stats.opensKey)

        crate.leaderboard = board

        board.registerStandardPlaceholders(
            plugin = plugin,
            prefix = "${crate.id}_leaderboard",
            emptyText = plugin.langYml.getString("top.empty-position").formatEco()
        ) { it.toInt().toString() }
    }
}
