package wiki.ecohub.ecocrates.envoys.ui

import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.bossbar.SharedBossBar
import wiki.ecohub.ui.text.toComponent

/**
 * The boss bar of the active envoy session, shown to every online player. Its title, colour,
 * style and progress refresh once a second.
 */
class EnvoyBossBarManager(
    private val plugin: EcoPlugin,
    private val sessions: EnvoySessions
) {

    @Volatile
    private var shared: SharedBossBar? = null

    @Volatile
    private var barCategoryId: String? = null

    @Volatile
    private var tick = 0

    fun refresh() {
        val session = sessions.active
        val bossbar = session?.run { category.bossbar }

        if (session == null || bossbar == null) {
            clear()
            return
        }

        if (barCategoryId != session.category.id) {
            clear()
        }

        val active = shared ?: SharedBossBar(
            plugin,
            BossBar.bossBar(Component.empty(), 0f, bossbar.color, bossbar.style)
        ).also { created ->
            shared = created
            barCategoryId = session.category.id
            tick = 0
        }

        if (tick % REFRESH_TICKS == 0) {
            active.bar
                .name(bossbar.getName(session.category, session).toComponent())
                .color(bossbar.color)
                .overlay(bossbar.style)
                .progress(bossbar.getProgress(session.category, session).toFloat())
        }

        tick++

        active.showTo(Bukkit.getOnlinePlayers())
    }

    /**
     * Removes the bar entirely. Called when a session ends, whether by timeout, the last crate
     * being collected, or the plugin disabling or reloading.
     */
    fun clear() {
        shared?.hideAll()
        shared = null
        barCategoryId = null
        tick = 0
    }

    private companion object {
        const val REFRESH_TICKS = 20
    }
}
