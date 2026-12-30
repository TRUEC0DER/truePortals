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

## Particles · `particle`

```yaml
run:
  - 'particle type:END_ROD count:36' # Region boundaries
  - 'particle type:FLAME world:world x:11 y:67 z:10.5' # Specified coordinates
```

| Argument | Description | Default |
| --- | --- | --- |
| `type` | Particle type without additional data | **Required** |
| `count` | Number of particles (1–256) | 24 along the edges, 1 at a point |
| `world`, `x`, `y`, `z` | Fixed location. All four are required for Nether and End portals. | [Region boundaries](regions.md) |

## Cancelling an event and stopping instructions

| Instruction | Cancels activation or entry | Stops the chain |
| --- | :---: | :---: |
| `cancel-event` | **Yes** | No |
| `stop-chain` | No change | **Yes** |
| `cancel-and-stop` | **Yes** | **Yes** |

Both `stop-chain` and `cancel-and-stop` skip the remaining groups of the same event. To display a title when entry is disabled, put `title` before `cancel-and-stop`.
