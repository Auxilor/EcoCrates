package wiki.ecohub.ecocrates.commands

import wiki.ecohub.ecocrates.commands.target.GiveTargets
import wiki.ecohub.ecocrates.commands.target.TargetCommands
import wiki.ecohub.ecocrates.conversion.service.Converters
import wiki.ecohub.ecocrates.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.placed.PlacedCrates
import wiki.ecohub.ecocrates.envoys.service.EnvoyCategory
import wiki.ecohub.ecocrates.envoys.service.EnvoyItems
import wiki.ecohub.ecocrates.envoys.service.EnvoyPoints
import wiki.ecohub.ecocrates.envoys.service.session.EnvoySessions
import wiki.ecohub.ecocrates.keys.service.SharedKey
import wiki.ecohub.ecocrates.keys.ui.KeyMenu
import wiki.ecohub.ecocrates.pouches.service.Pouch
import wiki.ecohub.ecocrates.rewards.service.Reward
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin

/** Everything the commands call, built once at the composition root. */
class CommandServices(
    val plugin: EcoPlugin,
    private val catalogue: CommandCatalogue,
    private val crateTools: CrateCommandTools,
    private val envoyTools: EnvoyCommandTools,
    val grantPending: (Player) -> Unit
) {
    val crates: ConfigDrivenRegistry<Crate>
        get() = catalogue.crates

    val keys: ConfigDrivenRegistry<SharedKey>
        get() = catalogue.keys

    val rewards: ConfigDrivenRegistry<Reward>
        get() = catalogue.rewards

    val pouches: ConfigDrivenRegistry<Pouch>
        get() = catalogue.pouches

    val envoys: ConfigDrivenRegistry<EnvoyCategory>
        get() = catalogue.envoys

    val placedCrates: PlacedCrates
        get() = crateTools.placedCrates

    val keyMenu: KeyMenu
        get() = crateTools.keyMenu

    val converters: Converters
        get() = crateTools.converters

    val envoySessions: EnvoySessions
        get() = envoyTools.sessions

    val envoyPoints: EnvoyPoints
        get() = envoyTools.points

    val envoyItems: EnvoyItems
        get() = envoyTools.items

    val giveTargets: GiveTargets by lazy { GiveTargets(this) }

    val targets: TargetCommands by lazy { TargetCommands(this) }

    /** Reloads the placed-crate particle animations, as `/ecocrates reload` does. */
    fun reloadAnimations() {
        crateTools.reloadAnimations()
    }
}

/** Every config folder the commands look entries up in. */
class CommandCatalogue(
    val crates: ConfigDrivenRegistry<Crate>,
    val keys: ConfigDrivenRegistry<SharedKey>,
    val rewards: ConfigDrivenRegistry<Reward>,
    val pouches: ConfigDrivenRegistry<Pouch>,
    val envoys: ConfigDrivenRegistry<EnvoyCategory>
)

/** The crate services the commands use. */
class CrateCommandTools(
    val placedCrates: PlacedCrates,
    val keyMenu: KeyMenu,
    val converters: Converters,
    val reloadAnimations: () -> Unit
)

/** The envoy services the commands use. */
class EnvoyCommandTools(
    val sessions: EnvoySessions,
    val points: EnvoyPoints,
    val items: EnvoyItems
)
