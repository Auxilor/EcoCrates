package wiki.ecohub.ecocrates.crates.service.roll

import wiki.ecohub.core.registry.Registry

/** Every roll animation a crate or pouch can name in its `roll` setting. */
class Rolls : Registry<RollFactory<*>>()
