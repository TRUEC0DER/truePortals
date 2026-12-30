# Plugin config

[← Documentation](README.md) · [Русский](ru/configuration.md)

**Paper 1.18.2** · **Java 17**

Stop the server, put `truePortals-2.0.0.jar` in `plugins/` and start the server. Use `/tportals info` to check the status of the Nether and End portals.

## [config.yml](../plugin/src/main/resources/config.yml)

```yaml
locale: en # Supported languages - en / ru
portals-per-page: 3 # Number of portals per page in /tportals info (minimum 1)
update:
  check: true # Check for updates on server startup
  auto: false # Download updates for the next restart (requires check: true)
works:
  players: true # Execute on-enter instructions for players
  entities: true # Execute on-enter instructions for other entities (Nether and End)
```

> [!NOTE]
> If `works.players` is set to `false`, players will also ignore entry restrictions and changed destinations. These settings do not affect `on-activate` or `on-tick`.

## Plugin files

| `plugins/truePortals/` | Settings |
| --- | --- |
| `portal/nether.yml`, `portal/end.yml` | [Portal presets](portals.md) |
| `portal/region.yml.example` | [Custom portal example](regions.md) |
| `messages/` | [Plugin messages](messages.md) |

Use `/tportals reload` to apply the changes. If a file contains an error, the previous settings remain active.

## Updating from 1.x

On startup, the plugin transfers `portals`, `activation`, `destinations`, activation messages and entry titles to presets. Existing presets are kept. Backups of the config and the selected language file are saved in `plugins/truePortals/backups/legacy-…/`.
