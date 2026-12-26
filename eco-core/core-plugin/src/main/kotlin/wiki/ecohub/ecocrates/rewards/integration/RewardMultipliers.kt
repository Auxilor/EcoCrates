package wiki.ecohub.ecocrates.rewards.integration

import wiki.ecohub.core.platform.PermissionMultipliers
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The reward chance multipliers players get from permissions, set in `permission-multipliers` in
 * config.yml.
 */
fun rewardMultipliers(plugin: EcoPlugin): PermissionMultipliers =
    PermissionMultipliers({ plugin.configYml.getSubsections("permission-multipliers") }) { multiplier ->
        "Gives a ${multiplier}x chance multiplier in crate rewards"
    }
