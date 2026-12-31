---
title: "How to Make an Envoy"
sidebar_position: 5
---

An envoy is a timed event: reward crates spawn around the world and players race to find and open them. Envoy crates have no roll animation, no reroll, and need no key, physical or virtual: right-clicking one gives exactly one reward instantly. Only one envoy can run at a time, across the whole server. This page covers making one from scratch.

## Quick start

1. Open the `/envoys/` folder inside the EcoCrates plugin folder.
2. Copy `_example.yml` and rename it to your envoy's ID, e.g. `airdrop.yml`.
3. Set the `name`, `duration`, and how it should `start`.
4. Pick a `location-type` and configure `radius` (or set points in game later).
5. Add one or more `rarities`, each with its own `rewards` pool.
6. Run `/ecocrates reload`, then `/ecocrates envoy start <envoy>` to test it.
7. Right-click a spawned crate to confirm it gives a reward instantly.

:::tip
`_example.yml` is included as a reference and is **never loaded**, so copy or rename it to make a real envoy. You can also organise envoys into subfolders inside `envoys/`, and they'll still load.
:::

## Naming and IDs

The file name without `.yml` is the envoy's ID. This is what you use in commands, effects, and placeholders.

:::warning ID rules
IDs may only contain lowercase letters, numbers, and underscores (a-z, 0-9, _). No spaces, capitals, or hyphens, or the envoy will not load.
:::

## The structure of an envoy

| Part | What it controls |
| --- | --- |
| **Name and duration** | The display name and how long a session lasts |
| **Starting** | When the envoy starts on its own |
| **Location** | Where crates spawn, how many, and whether they fall from the sky |
| **Rarities** | The kinds of crate that spawn, their rewards, looks and effects |
| **Session effects** | Effects that run when a session starts and ends |
| **Start flare** | An optional item players use to start the envoy |
| **Compass** | An optional item that marks nearby crates on the locator bar |
| **Bossbar** | The bar shown to every player during a session |

```yaml
# === Name and duration: what it is called and how long it lasts ===
name: "Example Envoy" # The display name of the envoy.
duration: 6000 # How long a session lasts, in ticks (6000 = 5 minutes). The session also ends early if every crate gets collected.

# === Starting: when it starts on its own ===
start:
  time: # A list of 24h HH:mm times. If this list is not empty, interval is ignored.
    - "12:00"
    - "18:30"
  interval: 36000 # Ticks between automatic starts, only used when time is empty. Set to 0 to never auto-start.

# === Location: where crates spawn ===
location-type: radius # radius or points.
radius: # Only used when location-type is radius.
  center:
    world: world
    x: 0
    y: 70
    z: 0
  x_radius: 200
  y_radius: 20
  z_radius: 200
fall: # Optional. Crates float down from the sky instead of appearing in place.
  enabled: false
  height: 30 # How many blocks above its spawn point a crate starts falling from.
  speed: 0.25 # How many blocks a crate falls each tick. Lower is slower.
min-spawns: 8 # The fewest crates in one session.
max-spawns: 15 # The most crates in one session.

# === Rarities: the kinds of crate that spawn ===
rarities:
  - id: common # Unique within this envoy. Used by the envoy_type filter.
    display_name: "&aCommon"
    weight: 80 # Relative chance this rarity fills a given spawn slot.
    collection_cooldown: 100 # Per-player ticks between collecting crates of this rarity. Not kept across restarts.
    show_on_compass: true # Whether this rarity shows up on envoy compasses.
    compass_color: "#a8e063" # The locator bar dot colour, a colour name or hex. Remove to use the client's default colour.
    rewards: # Reward IDs from the rewards folder. One is picked per open, using each reward's own weight.
      - 1000_coins
      - stack_of_emeralds
    block: chest # An eco block lookup string.
    hologram:
      message: "&a&lCOMMON ENVOY"
      height: 1.5
    item-display: # A floating item above the crate, cycling this rarity's rewards.
      enabled: true
      height: 1.0
      delay: 30 # Ticks between showing a new item.
      name: "&fYou could win:"
    fireworks: # Fired when a crate of this rarity spawns.
      enabled: true
      amount: 1
      type: ball # ball, large_ball, burst, star or creeper.
      colors: # Colour names or hex codes.
        - lime
        - "#a8e063"
    spawn-sound: # Played at the crate when it spawns. Remove it or set enabled to false to turn it off.
      enabled: true
      sound: entity_experience_orb_pickup
      pitch: 1.0 # Can also be a range, e.g. "0.8..1.2".
      volume: 1.0
    open-effects: # Effects run when a player collects this crate.
      - id: send_message
        args:
          message: "&aYou found a %envoy_rarity% &aenvoy and won %reward%&a!"

# === Session effects: run once for the whole session ===
start-effects: # Run when a session starts.
  - id: broadcast
    args:
      message: "&6An %envoy_category% &6envoy has landed! &f%envoy_crates% &6crates are up for grabs."
end-effects: # Run when a session ends, by timeout or by the last crate being collected.
  - id: broadcast
    args:
      message: "&6The %envoy_category% &6envoy is over! &f%envoy_top_collector% &6collected the most, with &f%envoy_top_collector_amount%&6."

# === Start flare: an item that starts the envoy ===
start-flare:
  enabled: true
  item: firework_rocket name:"&6Envoy Flare" # An eco item lookup string.
  lore:
    - "&fRight click to call in an envoy!"
  crafting: # Remove this whole block to make the flare uncraftable.
    enabled: true
    permission: ecocrates.craft.flare # Remove to let everyone craft it.
    shapeless: false
    recipe:
      - air
      - gunpowder
      - air
      - gunpowder
      - firework_rocket
      - gunpowder
      - air
      - gunpowder
      - air
  cooldown-ticks: 12000 # Per-player cooldown between flare uses (10 minutes).
  reset-schedule: true # Whether using a flare resets this envoy's scheduled timer.
  price: # Optional. An extra cost, on top of using up the flare item.
    type: coins
    value: 5000
    display: "&e%value% coins"

# === Compass: an item that marks nearby crates ===
compass:
  enabled: true
  item: compass name:"&bEnvoy Compass" # An eco item lookup string.
  lore:
    - "&fRight click during an envoy to"
    - "&ftrack the nearest crates."
  crafting: # Remove this whole block to make the compass uncraftable.
    enabled: true
    permission: ecocrates.craft.compass # Remove to let everyone craft it.
    shapeless: false
    recipe:
      - air
      - redstone
      - air
      - redstone
      - compass
      - redstone
      - air
      - redstone
      - air
  duration: 1200 # How long one compass lasts once used, in ticks (1 minute).
  cooldown-ticks: 2400 # Per-player cooldown between compass uses.
  max-tracked: 3 # How many crates one compass marks at once, nearest first.
  range: 500 # Only mark crates within this many blocks. 0 for unlimited.
  price: # Optional. An extra cost, on top of using up the compass item.
    type: coins
    value: 1000
    display: "&e%value% coins"

# === Bossbar: shown to every player during a session ===
bossbar:
  enabled: true
  name: "&6%envoy_category% &7- &f%envoy_remaining_crates%&7/&f%envoy_total_crates% crates left &7- &f%envoy_remaining_time%" # Defaults to the envoy's display name.
  color: YELLOW # PINK, BLUE, RED, GREEN, YELLOW, PURPLE or WHITE.
  style: SOLID # SOLID, SEGMENTED_6, SEGMENTED_10, SEGMENTED_12 or SEGMENTED_20.
```

### Name and duration

```yaml
name: "Example Envoy"
duration: 6000
```

`duration` is in ticks. The session also ends early if every crate gets collected.

### Starting

Envoys can start automatically on a schedule, or be started by hand with a command, a flare or an effect.

```yaml
start:
  time:
    - "12:00"
    - "18:30"
  interval: 36000
```

When `time` has entries, the envoy starts at those times and `interval` is ignored. Leave `time` empty to start every `interval` ticks instead, or set `interval` to `0` to start only by command or flare.

### Location

Where crates spawn. Pick exactly one mode.

```yaml
location-type: radius
```

`radius` rolls a random point inside a box:

```yaml
radius:
  center:
    world: world
    x: 0
    y: 70
    z: 0
  x_radius: 200
  y_radius: 20
  z_radius: 200
```

`points` picks from a fixed set of locations you mark in game with `/ecocrates envoy set <envoy> <current|x y z>`. Points are stored in `envoypoints.yml`, not in this file.

:::info
`envoypoints.yml` is internal storage, not something you hand-edit. Because points live outside `<envoy>.yml`, reloading the plugin or updating this file can never wipe the spawn points you've set.
:::

```yaml
min-spawns: 8
max-spawns: 15
```

`min-spawns` and `max-spawns` are for the **whole session**, rolled once when it starts, not per rarity. Once the total is rolled, each slot is filled by whichever rarity wins the weighted roll.

```yaml
fall:
  enabled: true
  height: 30
  speed: 0.25
```

With `fall` enabled, each crate starts `height` blocks above its spawn point and floats down `speed` blocks per tick, then lands with its fireworks and spawn sound. A crate can't be claimed until it lands. Leave the section out, or set `enabled: false`, for crates to appear in place. Crates restored after a restart are placed straight away.

### Rarities

Each envoy needs at least one rarity. Add as many as you want; the shipped example also has a `legendary` rarity with `show_on_compass: false`, so finding one is down to luck.

`weight` is the relative chance a rarity fills a spawn slot. `rewards` picks from the same reward pool as crates, using each reward's own weight.

`collection_cooldown` is per player, per rarity, and lives in memory only: it resets on a plugin or server restart, unlike most other cooldowns in the plugin.

`open-effects` run when a player collects a crate of this rarity. `%envoy_rarity%` also reaches the reward's own `win-effects`, so a reward config can announce which rarity it came from.

### Session effects

`start-effects` and `end-effects` run once for the whole session, with no single player attached, so player-scoped effects like `send_message` can't be used directly. Two ways round it:

- `broadcast`, which needs no player at all.
- `all_players`, which runs nested effects once per online player, carrying the envoy placeholders through so `%player%` and e.g. `%envoy_top_collector%` both resolve inside it.

```yaml
end-effects:
  - id: all_players
    args:
      effects:
        - id: send_message
          args:
            message: "&7%player%&7, the envoy is over. &f%envoy_top_collector% &7won it."
        - id: play_sound
          args:
            sound: entity_player_levelup
            pitch: 1.0
            volume: 1.0
```

### Start flare

An optional item that lets players start this envoy themselves, without a command.

:::warning Cumulative cost
If `start-flare` is enabled, the flare item must be held and is **always** used up on a successful start. If `price` is also configured, it's charged **first**, before the item is used up. There's no price-only flare: the item is always required.
:::

`reset-schedule: false` means using the flare doesn't push back the envoy's own scheduled timer: its next `time` or `interval` start still happens on the original schedule.

### Compass

An optional item that marks nearby envoy crates on the vanilla locator bar.

:::info Requirements
The compass needs Minecraft **1.21.6+** (the vanilla locator bar) and eco **2026.31+**.
:::

- The compass is used up at **activation**, not at expiry. Relogging loses whatever time was left, and nothing is refunded.
- It's per envoy: activating one while a *different* envoy's session is running, or with no session running at all, is refused.
- It marks the nearest `max-tracked` crates within `range` blocks. If nothing is trackable when it's used, the item is **not** used up and a message explains why.
- `show_on_compass` on a rarity only affects the compass. `/ecocrates envoy locate` still lists every crate, since it's admin tooling.

### Bossbar

Shown to every online player for the duration of the session, and cleared the instant it ends, for any reason. If `name` is left out, the bar shows the envoy's display name. Its placeholders are EcoCrates' own, not PlaceholderAPI, so they work without PlaceholderAPI installed.

## Internal placeholders

| Placeholder | Where | What it returns |
| --- | --- | --- |
| `%envoy_category%` | Everywhere below, and matching language file messages | The envoy's display name |
| `%envoy_rarity%` | `open-effects`, reward `win-effects` | The rarity's display name |
| `%reward%` | `open-effects` | The won reward's name |
| `%reward_id%` | `open-effects` | The won reward's ID |
| `%envoy_crates%` | `start-effects` | How many crates the session spawned |
| `%envoy_top_collector%` | `end-effects` | Name of whoever collected the most |
| `%envoy_top_collector_amount%` | `end-effects` | How many they collected |
| `%envoy_crates_collected%` | `end-effects` | Total collected this session |
| `%envoy_crates_remaining%` | `end-effects` | Crates left standing when it ended |
| `%envoy_remaining_crates%` | `bossbar.name` | Crates still standing |
| `%envoy_total_crates%` | `bossbar.name` | Crates the session spawned |
| `%envoy_remaining_time%` | `bossbar.name` | Time left, as `m:ss` |
| `%envoy_remaining_seconds%` | `bossbar.name` | Time left in seconds, for maths |

:::tip Troubleshooting
- **Envoy won't load?** Check the file name is lowercase letters, numbers, and underscores only, then run `/ecocrates reload`.
- **No crates spawn in points mode?** Set points in game with `/ecocrates envoy set <envoy> <current|x y z>`.
- **Envoy never starts on its own?** Check `start.time` or `start.interval`. An empty `time` list with `interval: 0` only starts by command or flare.
- **`send_message` does nothing in `start-effects`?** Session effects have no player. Wrap it in `all_players`.
- **Compass refused?** It only works while this envoy's session is running, and only when a crate is within `range`.
:::

<hr/>

## Where to go next

- **Rewards:** envoy rarities pick from the same reward pool as crates, see [How to Make a Reward](how-to-make-a-reward).
- **Commands:** start, end, and locate envoys with [Commands and Permissions](commands-and-permissions).
- **Placeholders:** show live envoy status anywhere with [PlaceholderAPI](placeholderapi).
- **Defaults:** the shipped envoys live [here](https://github.com/Auxilor/EcoCrates/tree/master/eco-core/core-plugin/src/main/resources/envoys).
