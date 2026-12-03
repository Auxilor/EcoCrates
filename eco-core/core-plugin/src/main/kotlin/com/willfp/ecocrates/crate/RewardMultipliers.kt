package com.willfp.ecocrates.crate

import com.willfp.ecocrates.plugin
import wiki.ecohub.core.platform.PermissionMultipliers

/**
 * The reward chance multipliers players get from permissions, set in `permission-multipliers` in
 * config.yml.
 */
val rewardMultipliers by lazy {
    PermissionMultipliers({ plugin.configYml.getSubsections("permission-multipliers") }) { multiplier ->
        "Gives a ${multiplier}x chance multiplier in crate rewards"
    }
}
