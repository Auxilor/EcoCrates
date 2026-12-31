<div align="center">

# EcoCrates

**Crates, keys, pouches and envoys, set up in config files.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoCrates?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecocrates)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoCrates/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoCrates/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/14691?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoCrates/14691)
[![Players](https://img.shields.io/bstats/players/14691?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoCrates/14691)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecocrates) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Reward control.** Weights with maths and placeholders, chance multipliers for ranks, and win limits.
- **Opening animations.** CS:GO style, encircle, flash and more, with rerolls.
- **Flexible access.** Physical keys, virtual keys or a price, with keys that can be shared between crates.
- **Envoys.** Timed events where reward crates appear around the world.
- **Pouches.** Single-use rewards that open from the player's hand.
- **Migration.** Converts setups from other crate plugins with one command.

## Buy

| | |
| --- | --- |
| **EcoCrates** | [EcoHub](https://ecohub.wiki/resources/ecocrates), [SpigotMC](https://www.spigotmc.org/resources/100855/), [BuiltByBit](https://builtbybit.com/resources/23944/), [VoxelShop](https://polymart.org/resource/2149) or [McModels](https://mcmodels.net/products/16912/ecocrates/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoCrates and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecocrates) covers everything. Good places to start:

- [How to Make a Reward](ecohub/ecocrates/how-to-make-a-reward.md)
- [How to Make a Key](ecohub/ecocrates/how-to-make-a-key.md)
- [How to Make a Crate](ecohub/ecocrates/how-to-make-a-crate.md)
- [Animations / Rolls](ecohub/ecocrates/roll-animations.md)
- [How to Make an Envoy](ecohub/ecocrates/how-to-make-an-envoy.md)
- [How to Make a Pouch](ecohub/ecocrates/how-to-make-a-pouch.md)
- [Migrating / Converting from Other Crate Plugins](ecohub/ecocrates/migration.md)
- [PlaceholderAPI](ecohub/ecocrates/placeholderapi.md)
- [Commands and Permissions](ecohub/ecocrates/commands-and-permissions.md)
- [Plugin Config](ecohub/ecocrates/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoCrates
cd EcoCrates
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoCrates:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoCrates is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
