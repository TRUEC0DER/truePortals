# Placeholders

[← Documentation](README.md) · [Русский](ru/placeholders.md)

| Player | Value |
| --- | --- |
| `%player_name%` | Player name |
| `%player_uuid%` | Unique player ID |
| `%player_world%` | Current world name |
| `%player_x%`, `%player_y%`, `%player_z%` | Current block coordinates |

| Portal | Value |
| --- | --- |
| `%portal_id%` | File name without `.yml` or the ID registered by a plugin |
| `%portal_type%` | `NETHER`, `THE_END` or `REGION` |
| `%portal_trigger%` | `on-activate`, `on-enter` or `on-tick` |

These placeholders work without additional plugins. If **PlaceholderAPI** is installed, you can also use its placeholders in instructions executed for a player.

## Examples

```yaml
run:
  - 'message text:"Welcome, %player_name%! Portal ID: %portal_id%"'
```

For example, if Alex enters the [portal](regions.md) specified in `gate.yml`, the message will be “Welcome, Alex! Portal ID: gate”.

```yaml
run:
  - 'destination world:world x:%player_x% y:100 z:%player_z%'
```

The player is teleported to Y = 100 in `world`. X and Z are taken from the player’s current block when `destination` runs. If entry was cancelled, this block can be outside the region.

- `on-tick` — Only `%portal_id%`, `%portal_type%` and `%portal_trigger%` are available.
- `world`, `as` — Placeholders are not supported.

If a numeric argument receives an invalid value, the plugin logs a warning and skips that instruction. For `destination` the original teleport stays cancelled.
