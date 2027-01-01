# Instructions

[← Documentation](README.md) · [Русский](ru/instructions.md)

Instructions are specified in `run` in a [portal preset](portals.md) and executed from top to bottom. Argument format — `name:value`. Use double quotes for values with spaces.

## Chat and titles · `message` / `title`

```yaml
run:
  - 'message text:"<green>Welcome, %player_name%!"' # Chat message
  - 'title title:"<gold>Market" subtitle:"<gray>Shops are open"' # Title and subtitle
```

`message` requires `text`. You can specify `title`, `subtitle` or both. Both instructions require a player.

[Formatting guide](https://docs.papermc.io/adventure/minimessage/format/) · [Placeholders](placeholders.md)

## Commands · `command`

```yaml
run:
  - 'command line:"say %player_name% entered the market"' # Console (default)
  - 'command as:player line:"/tportals help"' # Player
```

`line` — Command with or without `/`. Use `as:console` or `as:player` to specify who executes it. Use only trusted values in console commands.

## Delay · `delay`

```yaml
run:
  - 'message text:"<green>Teleporting in a second..."'
  - 'delay ticks:20'
  - 'destination world:hub x:12.5 y:72 z:-8.5'
```

`ticks` is a required non-negative integer. At 20 TPS, `20` ticks is one second. Use `0` to continue immediately.

- In `on-enter` and `on-activate`, the following groups also wait. In [`on-tick`](regions.md), only the current group waits.
- If `destination` or `send_server` follows a delay, the plugin cancels the original teleport immediately and starts the new transfer after the pause.
- Pending actions are skipped if the player disconnects, the preset is removed or updated, or the plugin reloads its settings.

## Teleportation · `destination`

```yaml
run:
  - 'destination world:hub x:12.5 y:72 z:-8.5 yaw:90 pitch:0'
```

| Argument | Description | Default |
| --- | --- | --- |
| `x`, `y`, `z` | Coordinates, decimals allowed | **Required** |
| `world` | Destination world | Current world |
| `yaw`, `pitch` | Horizontal and vertical rotation | Current direction |

`destination` cancels the original teleport before the instructions run. The player is teleported when the plugin reaches `destination`. If the world is unavailable, the original teleport stays cancelled and the next instructions still run.

## Switching servers · `send_server`

```yaml
on-enter:
  - id: lobby
    run:
      - 'message text:"<green>Connecting to the lobby..."'
      - 'send_server server:lobby'
```

Add this group under `actions.on-enter` in a vanilla or [custom portal](regions.md). `server` is the server name in the proxy configuration (1–255 characters). Use it instead of `destination` for this route.

Requires a [BungeeCord-compatible proxy](https://docs.papermc.io/paper/dev/plugin-messaging/). For [Velocity](https://docs.papermc.io/velocity/configuration/), enable `bungee-plugin-message-channel = true` in `velocity.toml` under `[advanced]`.

> [!NOTE]
> Only applies to players on entry. The original teleport stays cancelled even if the proxy cannot connect the player. The next instructions run on the current server without waiting for confirmation.

## Particles · `particle`

```yaml
run:
  - 'particle type:END_ROD shape:outline count:36 inset:0.5'
  - 'particle type:REDSTONE shape:fill count:16 inset:0.2 color:#A55AE3 size:1.2'
  - 'particle type:DUST_COLOR_TRANSITION color:#A55AE3 to-color:#9BC8AD'
  - 'particle type:FLAME shape:center count:8 offset-x:0.3 offset-y:0.6 speed:0.02'
```

| Argument | Description | Default |
| --- | --- | --- |
| `type` | Particles without extra data, `REDSTONE` or `DUST_COLOR_TRANSITION` | **Required** |
| `shape` | `outline` along the edges, `fill` at random points inside, `center` at the center | `outline` |
| `inset` | Distance in blocks from each face of the region (≥ 0). Only for `outline` and `fill`. | `0` |
| `count` | Total particles per run (1–256) | 24 for a region, 1 at a point |
| `offset-x`, `offset-y`, `offset-z` | Spread along each axis (≥ 0) | `0` |
| `speed` | Speed (≥ 0). Effect depends on the particle type. | `0` |
| `color` | Dust color (`#RRGGBB`) | `#FF0000` for `REDSTONE` |
| `to-color` | Final color for `DUST_COLOR_TRANSITION`. Both colors are required. | — |
| `size` | Dust size (0.01–4) | `1` |

In a [region](regions.md) one block thick, `inset:0.5` places particles on the middle plane. The inset stops at the midpoint of each axis. It affects spawn positions only. Particle spread and movement can carry particles beyond the inset.

Use `color` and `size` only with `REDSTONE` or `DUST_COLOR_TRANSITION`. For a fixed point, specify `world`, `x`, `y` and `z` together and omit `shape` and `inset`. Nether and End portals require a fixed point.

```yaml
run:
  - 'particle type:FLAME world:world x:11 y:67 z:10.5'
```

## Cancelling an event and stopping instructions

| Instruction | Cancels activation or entry | Stops the chain |
| --- | :---: | :---: |
| `cancel-event` | **Yes** | No |
| `stop-chain` | No change | **Yes** |
| `cancel-and-stop` | **Yes** | **Yes** |

In `on-enter` and `on-activate`, both `stop-chain` and `cancel-and-stop` skip the remaining groups. In `on-tick`, they stop only the current group. To display a title when entry is disabled, put `title` before `cancel-and-stop`.
