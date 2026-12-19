package wiki.ecohub.ecocrates.crates.integration

import wiki.ecohub.ecocrates.core.error.LoadContext
import wiki.ecohub.ecocrates.core.permission.ChildPermissions
import wiki.ecohub.ecocrates.core.persistence.CrateDataKeys
import wiki.ecohub.ecocrates.core.registry.ConfigLoader
import wiki.ecohub.ecocrates.crates.model.HologramFrame
import wiki.ecohub.ecocrates.crates.service.Crate
import wiki.ecohub.ecocrates.crates.service.CrateAccess
import wiki.ecohub.ecocrates.crates.service.CrateDefinition
import wiki.ecohub.ecocrates.crates.service.CrateEffects
import wiki.ecohub.ecocrates.crates.service.CratePlacement
import wiki.ecohub.ecocrates.crates.service.CrateRewards
import wiki.ecohub.ecocrates.crates.service.CrateServices
import wiki.ecohub.ecocrates.crates.service.CrateStats
import wiki.ecohub.ecocrates.crates.service.HologramSettings
import wiki.ecohub.ecocrates.crates.service.PayToOpen
import wiki.ecohub.ecocrates.crates.service.RandomRewardSettings
import wiki.ecohub.ecocrates.crates.service.roll.RollFactory
import wiki.ecohub.ecocrates.keys.service.SharedKey
import wiki.ecohub.ecocrates.rewards.service.BonusChances
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.particle.Particles
import wiki.ecohub.modules.particles.animation.ParticleData
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects

/** Loads one file from `crates/`, after `keys/` and `rewards/` have loaded. */
class CrateLoader(
    private val plugin: EcoPlugin,
    private val dataKeys: CrateDataKeys,
    private val references: CrateReferences,
    private val readers: CrateReaders,
    private val services: CrateServices
) : ConfigLoader<Crate> {
    override fun load(id: String, config: Config, context: LoadContext): Crate? {
        val effects = effects(id, config)
        val keyId = config.getString("key")
        val sharedKey = references.keys.find(keyId)
        val rollId = config.getString("roll")
        val rollFactory = references.rolls[rollId]

        if (sharedKey == null) {
            context.unknown<Crate>(param = "key", value = keyId, known = references.keys.ids())
        }

        if (rollFactory == null) {
            context.unknown<Crate>(param = "roll", value = rollId, known = references.rolls.values().map { it.id })
        }

        return if (sharedKey == null || rollFactory == null) {
            null
        } else {
            build(id, config, sharedKey, rollFactory, effects)
        }
    }

    private fun build(
        id: String,
        config: Config,
        sharedKey: SharedKey,
        rollFactory: RollFactory<*>,
        effects: CrateEffects
    ): Crate {
        val crate = Crate(
            id = id,
            name = config.getFormattedString("name"),
            definition = CrateDefinition(
                sharedKey = sharedKey,
                rewards = rewards(id, config, rollFactory),
                placement = placement(id, config, rollFactory),
                access = access(id, config),
                effects = effects,
                stats = CrateStats(
                    opensKey = dataKeys.crateOpens(id),
                    lastWinnerKey = dataKeys.crateLastWinner(id),
                    lastRewardKey = dataKeys.crateLastReward(id)
                )
            ),
            preview = { readers.previews.build(config, it) },
            services = services
        )

        warnings(crate)

        return crate
    }

    private fun effects(id: String, config: Config) = CrateEffects(
        open = Effects.compileChain(
            config.getSubsections("open-effects"),
            NormalExecutorFactory.create(),
            ViolationContext(plugin, "Crate $id Opening Effects")
        ),
        finish = Effects.compileChain(
            config.getSubsections("finish-effects"),
            NormalExecutorFactory.create(),
            ViolationContext(plugin, "Crate $id Finish Effects")
        ),
        allFinish = Effects.compileChain(
            config.getSubsections("all-finish-effects"),
            NormalExecutorFactory.create(),
            ViolationContext(plugin, "Crate $id All Finish Effects")
        ),
        openConditions = Conditions.compile(
            config.getSubsections("open-conditions"),
            ViolationContext(plugin, "Crate $id Open Conditions")
        )
    )

    private fun rewards(id: String, config: Config, rollFactory: RollFactory<*>) = CrateRewards(
        rewards = config.getStrings("rewards").mapNotNull { rewardId ->
            references.rewards.find(rewardId).also { reward ->
                if (reward == null) {
                    plugin.logger.warning("Crate '$id' references unknown reward '$rewardId'")
                }
            }
        },
        bonusChances = BonusChances(config.getStrings("bonus-chances")),
        multiRewardSettings = readers.multiRewards.read(config),
        rollFactory = rollFactory
    )

    private fun placement(id: String, config: Config, rollFactory: RollFactory<*>): CratePlacement {
        val frames = config.getSubsections("placed.hologram.frames")
            .map { HologramFrame(it.getInt("tick"), it.getFormattedStrings("lines")) }
        val isShowingRandomReward = config.getBool("placed.random-reward.enabled")
        val animations = references.particleAnimations()

        return CratePlacement(
            hologram = HologramSettings(
                frames = frames,
                ticks = positiveTicks(id, config, "placed.hologram.ticks", frames.isNotEmpty()),
                height = config.getDouble("placed.hologram.height")
            ),
            randomReward = RandomRewardSettings(
                isEnabled = isShowingRandomReward,
                height = config.getDouble("placed.random-reward.height"),
                delay = positiveTicks(id, config, "placed.random-reward.delay", isShowingRandomReward),
                name = config.getFormattedString("placed.random-reward.name")
            ),
            particles = config.getSubsections("placed.particles").map { particle ->
                ParticleData(
                    Particles.lookup(particle.getString("particle")),
                    animations[particle.getString("animation")] ?: animations.spiral
                )
            },
            isShiftRightClickOpenAllEnabled = config.getBool("placed.shift-right-click-open-all"),
            isOpenAllEffectsPerKey = config.getBool("placed.open-all-effects-per-key"),
            hidesPlacedCrate = plugin.configYml.getBool("rolls.${rollFactory.id}.hide-placed-crate")
        )
    }

    private fun access(id: String, config: Config): CrateAccess {
        val currency = config.getString("pay-to-open.type")

        return CrateAccess(
            permission = ChildPermissions.getOrRegister(
                name = "ecocrates.open.$id",
                description = "Allows opening the $id crate",
                parent = "ecocrates.open.*"
            ),
            rerollPermission = ChildPermissions.getOrRegister(
                name = "ecocrates.reroll.$id",
                description = "Allows rerolling the $id crate",
                parent = "ecocrates.reroll.*"
            ),
            rerollProfile = readRerollProfile(config) {
                plugin.logger.warning(
                    "Crate '$id' uses the deprecated 'can-reroll' option. " +
                        "Migrate to the 'rerolls:' block (see the _example.yml crate). " +
                        "The old option still works for now but will be removed in a future release."
                )
            },
            payToOpen = PayToOpen(
                isEnabled = config.getBool("pay-to-open.enabled"),
                price = config.getDouble("pay-to-open.price"),
                currency = currency,
                format = config.getStringOrNull("pay-to-open.display") ?: "%value_commas% $currency"
            )
        )
    }

    private fun positiveTicks(id: String, config: Config, path: String, isUsed: Boolean): Int {
        val ticks = config.getInt(path)

        if (ticks <= 0 && isUsed) {
            plugin.logger.warning("Crate '$id' has $path set to $ticks, defaulting to 1.")
        }

        return ticks.coerceAtLeast(1)
    }

    private fun warnings(crate: Crate) {
        if (crate.rewards.isEmpty()) {
            plugin.logger.warning("Crate '${crate.id}' has no rewards - it can't be opened.")
        }

        if (crate.bonusChances.isUnsortedFor(crate.multiRewardSettings.bonusChanceMode)) {
            plugin.logger.warning(
                "Crate '${crate.id}' has bonus-chances that are not in descending order; " +
                    "they are sorted for the overall mode."
            )
        }
    }
}
