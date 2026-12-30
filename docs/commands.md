# Plugin commands and permissions

[← Documentation](README.md) · [Русский](ru/commands.md)

| Command | Description | Permission |
| --- | --- | --- |
| `/tportals [help]` | Show help | `trueportals.commands.help` |
| `/tportals info [page]` | Portals, plugins, groups and timers | `trueportals.commands.info` |
| `/tportals group` | Show usage or change group status | `trueportals.commands.group` |
| `/tportals reload` | Reload settings, messages and presets | `trueportals.commands.reload` |

You can also use `/trueportals`. Press Tab for suggestions. `/tportals info 2` — show the second page of the portal list.

## Group status

```text
/tportals group <portal> <event> <group> <enable|disable|toggle>
```

| Action | Command |
| --- | --- |
| Block Nether portal entry | `/tportals group nether on-enter deny-entry enable` |
| Allow entry again | `/tportals group nether on-enter deny-entry disable` |
| Disable Nether portal activation | `/tportals group nether on-activate deny-activate enable` |
| Prevent players from inserting Eyes of Ender into portal frames | `/tportals group end on-activate deny-activate enable` |
| Switch the status of the first group in `on-enter` | `/tportals group end on-enter #1 toggle` |

For End portals replace `nether` with `end`. Use the group ID or its number (`#1`, `#2`) from `/tportals info`.

Group changes are saved immediately in the preset file. [API portals](api.md) keep their settings in memory after `/tportals reload`.

## Bypass permissions

| Permission | Group | Bypasses |
| --- | --- | --- |
| `trueportals.except.portal` | `deny-entry` | Nether and End entry restrictions |
| `trueportals.except.portal.nether` | `deny-activate` | Nether activation restrictions |
| `trueportals.except.portal.end` | `deny-activate` | End activation restrictions |
| `trueportals.except.destination` | `redirect` | Custom destination |

- `trueportals.commands.*` — All plugin commands
- `trueportals.except.*` — All default bypass permissions
- `trueportals.*` — All of the above

> [!NOTE]
> **Server operators have these permissions by default.**

## Group permissions

Example for the `actions` section of a [portal preset](portals.md).

```yaml
on-enter:
  - id: welcome
    permission: market.enter # Permission required to run this group
    bypass-permission: market.skip.welcome # Permission to skip this group
    run:
      - 'message text:"Welcome, %player_name%!"'
```

If the player has both permissions, the plugin skips the entire group, including the message. Other groups are checked as usual. Both permissions are optional and cannot be used in `on-tick`.
