package com.willfp.ecocrates.envoys.service

import com.willfp.ecocrates.envoys.model.EnvoyFall
import com.willfp.ecocrates.envoys.model.EnvoySchedule
import com.willfp.ecocrates.envoys.model.RadiusBox
import com.willfp.ecocrates.envoys.model.SpawnLocationMode
import com.willfp.ecocrates.envoys.ui.EnvoyBossBar
import wiki.ecohub.rules.chain.Chain

/**
 * When an envoy runs and where its crates spawn.
 *
 * [duration] How long the envoy runs, in ticks.
 * [radiusBox] The spawn area for [SpawnLocationMode.RADIUS], or null if it has no valid world.
 */
class EnvoySpawning(
    val duration: Int,
    val schedule: EnvoySchedule,
    val locationMode: SpawnLocationMode,
    val radiusBox: RadiusBox?,
    val minSpawns: Int,
    val maxSpawns: Int
)

/** An envoy's optional features; each is null when switched off. */
class EnvoyExtras(
    val flare: EnvoyFlare?,
    val compass: EnvoyCompass?,
    val fall: EnvoyFall?,
    val bossbar: EnvoyBossBar?
)

/** The effect chains an envoy runs when it starts and ends. */
class EnvoyEffects(
    val start: Chain?,
    val end: Chain?
)
