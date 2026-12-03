---
title: "Plugin Config"
sidebar_position: 10
---

This is the server-wide config for EcoCrates, `config.yml`, found at `/plugins/EcoCrates/config.yml`. It holds storage, permission multipliers, the reroll and keys GUIs, and the shared animation and roll settings. Apply changes with `/ecocrates reload`.

:::warning
Changing `use-local-storage` only takes full effect after a server restart, since it switches where player data is read from. A reload alone can leave stale data loaded.
:::

## Default config.yml

```yaml
#
# EcoCrates
# by Auxilor
#

# Even if eco is set up to use a database, you can
# force EcoCrates to save to local storage to disable
# cross-server sync.
use-local-storage: false

no-key-velocity: 1.5 # The speed at which a player should be launched away from a crate if they try to open it without a key. Set to 0 to disable.
track-player-keys: false # If an NBT tag should be added to keys that links them to a player - will prevent stacking some keys.

chance-decimal-places: 2 # How many decimal places to show in the %chance% placeholder. Increase this to distinguish very rare rewards from each other.

leaderboard:
  # You can disable the per-crate opens leaderboards if you don't want them.
  enabled: true

  # The leaderboards are refreshed by eco, on the schedule set by the
  # leaderboards: section of eco's own config.yml.

# If a reward allows permission multipliers, the weights
# will be multiplied by highest-priority multiplier that a player
# has permission for - i.e. if a player has both vip and mvp permissions,
# than they'll have the mvp one applied as it has a higher priority.
permission-multipliers:
  - permission: ecocrates.multiplier.vip
    multiplier: 1.5
    priority: 1
  - permission: ecocrates.multiplier.mvp
    multiplier: 2
    priority: 2

reroll:
  rows: 3
  mask:
    items:
      - black_stained_glass_pane
      - green_stained_glass_pane
    pattern:
      - "122211111"
      - "120211011"
      - "122211111"
  title: "Accept your reward?"
  accept:
    row: 2
    column: 3
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column
  reroll:
    row: 2
    column: 7
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column
    item: orange_stained_glass_pane
    name: "&6Reroll"
    lore:
      - "&fNot happy with your item?"
      - "&fClick to try again for"
      - "&fa chance at something else!"
      - ""
      - "&fCost: &e%price%" # %price% shows the cost of the next reroll
  # The menu shown after a roll that shows several rewards at once.
  # Each reward is rerolled on its own; closing the menu accepts every reward.
  multi:
    title: "Accept your rewards?"
    rows: 4
    mask:
      items:
        - black_stained_glass_pane
        - green_stained_glass_pane
      pattern:
        - "122222221"
        - "100000001"
        - "100000001"
        - "122202221"
    # The slots the rewards show in, in order. Rewards beyond the last slot are still given.
    rewards:
      - { row: 2, column: 2 }
      - { row: 2, column: 3 }
      - { row: 2, column: 4 }
      - { row: 2, column: 5 }
      - { row: 2, column: 6 }
      - { row: 2, column: 7 }
      - { row: 2, column: 8 }
      - { row: 3, column: 2 }
      - { row: 3, column: 3 }
      - { row: 3, column: 4 }
      - { row: 3, column: 5 }
      - { row: 3, column: 6 }
      - { row: 3, column: 7 }
      - { row: 3, column: 8 }
    accept:
      row: 4
      column: 5
      locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column
      item: lime_stained_glass_pane
      name: "&aAccept all"
    # Lines added to the lore of each reward that can be rerolled. %price% shows the cost of its next reroll.
    reroll-lore:
      - ""
      - "&fClick to reroll this reward"
      - "&fCost: &e%price%"

# Options for crates and pouches that give more than one reward per open.
# A crate or pouch can override any of these in its own multi-reward section.
multi-reward:
  # How rolls with no multi-reward animation show several rewards.
  # sequential: the roll plays once per reward, one after another.
  # primary: the roll plays for the first reward, then the bonus rewards are given straight after.
  fallback: sequential
  # If bonus rewards can be rerolled at all.
  bonus-rerollable: true
  # How bonus-chances combine.
  # overall: each entry is the chance of getting at least that many rewards.
  # chained: an entry is only rolled if the one before it hit.
  # independent: each entry rolls on its own; the number of hits is the bonus count.
  bonus-chance-mode: overall

pay-to-open-confirm:
  enabled: true # If players must confirm in a GUI before paying to open a crate.
  rows: 3
  mask:
    items:
      - black_stained_glass_pane
    pattern:
      - "111111111"
      - "110111011"
      - "111111111"
  title: "Open %crate%?" # Supports %crate% and %price% placeholders.
  confirm:
    row: 2
    column: 3
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column
    item: lime_stained_glass_pane
    name: "&aConfirm"
    lore:
      - "&fOpen %crate% &ffor &e%price%" # Supports %crate% and %price% placeholders.
  cancel:
    row: 2
    column: 7
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column
    item: red_stained_glass_pane
    name: "&cCancel"
    lore: [ ]
  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

keygui:
  rows: 3
  mask:
    items:
      - black_stained_glass_pane
    pattern:
      - "111111111"
      - "110101011"
      - "111111111"
  title: "Your Keys (%page%/%max_page%)" # Supports %page% and %max_page% placeholders.

  page-change-sound: # The sound played when changing pages. Remove or set enabled to false to disable.
    enabled: true
    sound: ui.button.click
    pitch: 1.0
    volume: 1.0

  forwards-arrow: # The arrow for switching to the next page.
    item:
      active: arrow # Shown when there is a next page
      inactive: gray_dye # Shown on the last page. Remove to hide the button instead.
    name:
      active: "&fNext Page"
      inactive: "&7Next Page"
    row: 2
    column: 9
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  backwards-arrow: # The arrow for switching to the previous page.
    item:
      active: arrow # Shown when there is a previous page
      inactive: gray_dye # Shown on the first page. Remove to hide the button instead.
    name:
      active: "&fPrevious Page"
      inactive: "&7Previous Page"
    row: 2
    column: 1
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

animations:
  spiral:
    spirals-per-second: 0.5
    rises-per-second: 0.25
    radius: 1.5
    height: 1
    count: 1
  double_spiral:
    spirals-per-second: 0.25
    rises-per-second: 0.125
    radius: 1.5
    height: 1
    count: 1
  circle:
    spirals-per-second: 0.5
    radius: 1.5
    height: 1
    count: 1
  twirl:
    spirals-per-second: 0.5
    ticks: 80
    small-radius: 0.2
    large-radius: 1.2
    start-height: 2
    end-height: 0.7
    count: 1
  tilted_rings:
    spirals-per-second: 0.5
    radius: 1.5
    y-offset: 1
    x-offset: 1
    count: 1

rolls:
  # hide-placed-crate hides the placed crate's hologram and preview item from the
  # player who is rolling, for the duration of the roll. Only applies when opening
  # a physically placed crate, and only to the player opening it.
  csgo:
    filler:
      item: black_stained_glass_pane
      name: ""
    selector:
      item: lime_stained_glass_pane
      name: ""
    bias: 0.65
    scrolls: 35
    max-delay: 25
  flash:
    duration: 80
    wait: 20
    hide-placed-crate: false
  cycle:
    duration: 80
    wait: 20
    interval: 5
    height-offset: -1.0
    hide-placed-crate: true
  encircle:
    spin-time: 100
    reveal-time: 80
    items: 12
    radius: 3
    height: 1
    spins-per-second: 0.5
    rise-velocity: 0.05
    spin-velocity: 0.4
    reveal-velocity: 0.2
    hide-placed-crate: false
  elimination:
    candidates: 7
    interval: 12
    reveal-time: 30
    filler:
      item: black_stained_glass_pane
      name: ""
    eliminated:
      item: red_stained_glass_pane
      name: "&cEliminated!"
  pick:
    boxes: 3
    solo-reveal-time: 25 # How long only the picked box is shown before the others open
    reveal-time: 40 # How long everything stays on screen after the other boxes open
    auto-pick: 200
    title: "Pick a box!"
    box:
      item: chest
      name: "&e&lClick to pick!"
    filler:
      item: black_stained_glass_pane
      name: ""
  choose:
    reveal-time: 40 # How long the GUI stays open after picking before the crate finishes
    auto-pick: 200 # If the player doesn't pick in time, one is chosen for them
    title: "Choose your reward! (%page%/%max_page%)"
    mask:
      items:
        - gray_stained_glass_pane
        - black_stained_glass_pane
      pattern:
        - "222222222"
        - "211111112"
        - "1iiiiiii1"
        - "211111112"
        - "222222222"
    page-change-sound:
      enabled: true
      sound: ui.button.click
      pitch: 1.0
      volume: 1.0
    forwards-arrow:
      item:
        active: arrow
        inactive: gray_dye
      name:
        active: "&fNext Page"
        inactive: "&7Next Page"
      row: 5
      column: 6
      locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column
    backwards-arrow:
      item:
        active: arrow
        inactive: gray_dye
      name:
        active: "&fPrevious Page"
        inactive: "&7Previous Page"
      row: 5
      column: 4
      locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column
  match:
    to-match: 2
    min-scratches: 3
    reveal-time: 40
    auto-scratch: 100
    title: "Find a pair!"
    card:
      item: gray_stained_glass_pane
      name: "&e&lScratch!"
    filler:
      item: black_stained_glass_pane
      name: ""
  hologram:
    duration: 80
    wait: 20
    interval: 5
    height: 1.5
    rolling:
      - "&8>> &f%reward% &8<<"
    winner:
      - "&a&lYou won!"
      - "&f%reward%"
    hide-placed-crate: true
  vortex:
    items: 8
    start-radius: 3.0
    end-radius: 0.4
    start-height: 0.5
    end-height: 2.5
    spins-per-second: 1.0
    duration: 120
    eject-velocity: 0.6
    reward-hold-time: 25
    timeout: 400
    hide-placed-crate: false
  roulette:
    items: 8
    radius: 2.5
    height: 1.0
    steps: 32
    bias: 0.65
    max-delay: 12
    reveal-time: 30
    timeout: 400
    hide-placed-crate: false
  strike:
    height: 2.0
    flash-color: "#FFFFFF" # Colour of the lightning flash particle; name (e.g. lime) or hex
    rise-time: 30
    hang-time: 15
    reveal-time: 25
    interval: 5
    hide-placed-crate: false
  delivery:
    entity: allay
    spawn-distance: 5
    spawn-height: 1.5
    speed: 0.25
    hover-height: 1.4
    hand-over-time: 25
    timeout: 400
    hide-placed-crate: false
  orbit_collapse:
    items: 8
    radius: 2.5
    height: 1.5
    rise-velocity: 0.4
    orbit-velocity: 0.4
    collapse-velocity: 0.25
    spins-per-second: 0.75
    orbit-time: 100
    reward-hold-time: 30
    timeout: 400
    hide-placed-crate: false
  sky_drop:
    launch-height: 6
    rise-velocity: 0.6
    drop-velocity: 0.5
    pause: 20
    settle: 20
    decoy-count: 8
    decoy-spread: 0.25
    timeout: 400
    hide-placed-crate: false
  quick:
    height: 1.5
    rise-velocity: 0.05
    suspend: 10
    hide-placed-crate: false
  semi_instant:
    velocity:
      randomness: 0.2
      x: 0
      y: 0.3
      z: 0
    item-lifespan: 30
    hide-placed-crate: false
  slot_machine:
    filler:
      item: black_stained_glass_pane
      name: ""
    selector:
      item: yellow_stained_glass_pane
      name: ""
    symbols: 18
    spin-ticks: 36
    reel-stop-delay: 8
    spin-interval: 2
    start-pitch: 0.9
    pitch-step: 0.08
    hold-ticks: 30 # How long to show the won reward after the last reel stops

envoy:
  # How far to search outwards from a rolled spawn point for a legal (air) block
  # to place an envoy crate in. Larger values are more forgiving on uneven
  # terrain but cost more time when a session starts.
  spawn-scan-radius: 6
  # If a session that was running when the server stopped (or the plugin
  # reloaded) should be restored, with its crates re-placed and its remaining
  # duration resumed. If false, an interrupted session is simply discarded.
  restore-session-on-restart: true
```

## Multiple rewards

Two sections of `config.yml` cover crates and pouches that give more than one reward per open, set up with `bonus-chances` as described in [How to Make a Crate](how-to-make-a-crate#bonus-rewards).

### multi-reward

The server-wide defaults. A crate or pouch can override any of them, key by key, in its own `multi-reward` section, and keys it leaves out come from here. Missing keys use the defaults shown above.

| Key | Default | What it does |
| --- | --- | --- |
| `fallback` | `sequential` | How rolls with no multi-reward animation, such as rolls from other plugins, show several rewards. `sequential` plays the roll once per reward, each with its own reroll offer. `primary` plays the roll for the first reward and gives the bonus rewards straight after, with no animation or reroll for the bonus rewards. The first reward still gets its reroll offer. |
| `bonus-rerollable` | `true` | If bonus rewards can be rerolled at all. The first reward follows the crate's normal reroll rules. Ignored for pouches, which never offer rerolls. |
| `bonus-chance-mode` | `overall` | How `bonus-chances` combine into a number of bonus rewards: `overall`, `chained` or `independent`. |

### reroll.multi

The menu shown after an animation that shows several rewards at once. It lists every reward from the open. Clicking a reward rerolls only that one, and accepting or closing the menu gives every reward. It is laid out like the normal reroll GUI, and the `accept` button can use `locations` the same way.

| Key | What it does |
| --- | --- |
| `title` | The GUI title. |
| `rows` | Rows in the menu. |
| `mask` | The decorative filler items and pattern. |
| `rewards` | A list of `row` and `column` slots the rewards show in, in order. Rewards beyond the last slot are not shown, so they can't be rerolled, but they are still given. |
| `accept` | The button that keeps every reward. |
| `reroll-lore` | Lines added to the lore of each reward that can be rerolled. `%price%` shows the cost of its next reroll. Rewards that can't be rerolled show without these lines. |

If no reward from the open can be rerolled, the menu doesn't open.

<hr/>

## Where to go next

- **Rolls:** see each animation in action on [Animations / Rolls](roll-animations).
- **Multipliers:** set up rank chance multipliers in [Commands and Permissions](commands-and-permissions).
- **Defaults:** browse the shipped config [here](https://github.com/Auxilor/EcoCrates/blob/master/eco-core/core-plugin/src/main/resources/config.yml).
