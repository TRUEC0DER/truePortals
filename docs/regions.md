# Custom portals

[← Documentation](README.md) · [Русский](ru/regions.md)

In `plugins/truePortals/portal/`, make a copy of [region.yml.example](../plugin/src/main/resources/portal/region.yml.example). For example, name it `gate.yml` to create a portal with the ID `gate`.

## `gate.yml`

```yaml
type: REGION
region:
  world: world # World name
  pos1: [10, 64, 10] # First corner (X, Y, Z)
  pos2: [11, 66, 10] # Opposite corner (X, Y, Z)

tick-interval: 10 # Interval in ticks (default 20, 0 to disable)
actions:
  on-tick: # Every 10 ticks
    - id: outline
      run:
        - 'particle type:END_ROD shape:outline count:36 inset:0.5' # Center the outline in the portal
  on-enter: # When a player enters the region
    - id: welcome
      run:
        - 'message text:"<light_purple>Welcome, %player_name%!"'
```

Specify the block coordinates in either order and use `/tportals reload`. Both corners are included (2 × 3 × 1 blocks in this example).

Here `inset:0.5` places the outline at Z = 10.5. Use `shape:fill` to fill the same rectangle. The entry region stays the same.

When a player walks or teleports into the region, the message is sent once. To receive it again, the player has to leave and re-enter. Custom portals have no `on-activate` event.

## Teleportation on entry

Add `destination` to the `welcome` group. Specify a safe location outside the region.

```yaml
run:
  - 'message text:"<light_purple>Welcome, %player_name%!"'
  - 'destination world:hub x:12.5 y:72 z:-8.5'
```

To switch servers, replace `destination` with [`send_server server:lobby`](instructions.md). Use the server name from your proxy configuration.

## Timer · `on-tick`

Each group runs independently. While a group waits, it skips timer ticks without queuing them. This also applies to a [delay](instructions.md) at the end of the group.

With `tick-interval: 10` and `delay ticks:120`, a group that starts on tick 10 and finishes on tick 130 starts again on tick 140.

| `tick-interval` | Frequency at 20 TPS |
| --- | --- |
| `20` (default) | Once per second |
| `10` | Twice per second |
| `0` | Timer disabled, entry still works |

The timer runs even if the region is empty. Negative intervals are invalid. Use [particles](instructions.md) or console commands with [portal placeholders](placeholders.md).

**Disable particles for this portal**

```text
/tportals group gate on-tick outline disable
```
