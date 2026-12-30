# Portal presets

[← Documentation](README.md) · [Русский](ru/portals.md)

Portal presets are located in `plugins/truePortals/portal/`. The file name without `.yml` is the portal ID.

| File | Type | Applies to |
| --- | --- | --- |
| [nether.yml](../plugin/src/main/resources/portal/nether.yml) | `NETHER` | All Nether portals |
| [end.yml](../plugin/src/main/resources/portal/end.yml) | `END` | All End portals |
| [region.yml.example](regions.md) | `REGION` | One custom region |

Each preset contains groups of [instructions](instructions.md). Groups and instructions are executed from top to bottom.

| Event | Description |
| --- | --- |
| `on-activate` | When a Nether portal is lit or an Eye of Ender is placed in an empty frame |
| `on-enter` | When an entity is about to teleport through a portal or a player enters a region |
| `on-tick` | Once per preset at the specified [interval](regions.md) |

## Changing the destination

For example, to teleport players to `hub` when entering a Nether portal, change `on-enter` in `nether.yml`.

```yaml
type: NETHER # Portal type (NETHER / END / REGION)
actions:
  on-enter:
    - id: deny-entry # Group ID for /tportals group
      enabled: false # Disable the entry restriction
      bypass-permission: trueportals.except.portal
      run:
        - 'title title:"<red>Portal closed"'
        - 'cancel-and-stop' # Cancel the teleport and skip the following groups

    - id: redirect
      enabled: true # Enable the destination change
      bypass-permission: trueportals.except.destination
      run:
        - 'destination world:hub x:12.5 y:72 z:-8.5'
```

Specify a loaded world and safe coordinates, then use `/tportals reload`. For End portals edit `end.yml` (`type: END`).

Groups are enabled by default if `enabled` is omitted.

### When both groups are enabled

- Without [bypass permissions](commands.md), the player sees “Portal closed”. `cancel-and-stop` prevents `redirect` from running.
- With `trueportals.except.portal`, the player is teleported to `hub`.
- If the player also has `trueportals.except.destination`, the portal works as usual.
