package com.willfp.ecocrates.crate.placed

import com.willfp.ecocrates.plugin
import wiki.ecohub.modules.particles.ParticleAnimations

/**
 * The particle animations placed crates play, set in the `animations` section of config.yml.
 */
val crateParticleAnimations by lazy {
    ParticleAnimations { plugin.configYml.getSubsection("animations") }
}
