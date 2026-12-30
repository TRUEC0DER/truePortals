# Plugin messages

[← Documentation](README.md) · [Русский](ru/messages.md)

The language is specified in [config.yml](configuration.md). Message files are located in `plugins/truePortals/messages/`.

| Language | `config.yml` | Messages |
| --- | --- | --- |
| English | `locale: en` | [lang_en.yml](../plugin/src/main/resources/messages/lang_en.yml) |
| Русский | `locale: ru` | [lang_ru.yml](../plugin/src/main/resources/messages/lang_ru.yml) |

Messages and titles displayed when activating or entering a portal are configured in the [portal preset](portals.md).

| Parameter | Description |
| --- | --- |
| `command-help` | Help text |
| `preset-guide.group-usage` | Usage example for `/tportals group` |
| `preset-commands` | Group states and empty lists |
| `preset-info` | Portal headers, plugin names, groups and page navigation |
| `not-perms`, `need-correct-args` | Permission and argument errors |
| `reload.info`, `update` | Reload confirmation and update notices |

## `/tportals info`

```yaml
preset-commands:
  enabled: '<#9BC8AD>Enabled' # Group enabled
  disabled: '<red>Disabled' # Group disabled
preset-info:
  # Portal ID, type and plugin name
  preset: '<#A55AE3>| » <white>%preset%</white> (%type%) · <gray>%plugin%'
  trigger: '<#A55AE3>| %trigger%' # Event name
  group: '<#A55AE3>|   <white>%group%</white> » %status%' # Group name and status
  # Current page, total pages and navigation buttons
  pagination: '<#A55AE3>| %previous%Page <white>%page%</white>/<white>%pages%</white>%next%'
```

If `%plugin%` is missing from `preset-info.preset`, the plugin adds `preset-info.plugin` at the end of the line.

`/tportals reload` — Reload plugin messages
