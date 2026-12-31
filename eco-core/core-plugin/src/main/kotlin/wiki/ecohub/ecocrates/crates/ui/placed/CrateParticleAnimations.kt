package wiki.ecohub.ecocrates.crates.ui.placed

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.particles.animation.ParticleAnimations

/** The particle animations placed crates can use, tuned in config.yml `animations`. */
fun crateParticleAnimations(plugin: EcoPlugin): ParticleAnimations =
    ParticleAnimations { plugin.configYml.getSubsection("animations") }
