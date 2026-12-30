# Сообщения плагина

[← Документация](README.md) · [English](../messages.md)

Язык плагина указывается в [config.yml](configuration.md). Файлы сообщений находятся в `plugins/truePortals/messages/`.

| Язык | `config.yml` | Файл сообщений |
| --- | --- | --- |
| English | `locale: en` | [lang_en.yml](../../plugin/src/main/resources/messages/lang_en.yml) |
| Русский | `locale: ru` | [lang_ru.yml](../../plugin/src/main/resources/messages/lang_ru.yml) |

Сообщения и заголовки при активации портала и входе в него настраиваются в [пресете портала](portals.md).

| Параметр | Описание |
| --- | --- |
| `command-help` | Текст справки |
| `preset-guide.group-usage` | Пример для `/tportals group` |
| `preset-commands` | Статусы групп и сообщения о пустых списках |
| `preset-info` | Заголовки порталов, имена плагинов, группы и навигация |
| `not-perms`, `need-correct-args` | Ошибки прав и аргументов |
| `reload.info`, `update` | Подтверждение перезагрузки и уведомления об обновлениях |

## `/tportals info`

```yaml
preset-commands:
  enabled: '<#9BC8AD>Включено' # Группа включена
  disabled: '<red>Выключено' # Группа выключена
preset-info:
  # ID портала, тип и название плагина
  preset: '<#A55AE3>| » <white>%preset%</white> (%type%) · <gray>%plugin%'
  trigger: '<#A55AE3>| %trigger%' # Название события
  group: '<#A55AE3>|   <white>%group%</white> » %status%' # Название и статус группы
  # Текущая страница, количество страниц и кнопки переключения
  pagination: '<#A55AE3>| %previous%Страница <white>%page%</white>/<white>%pages%</white>%next%'
```

Если в `preset-info.preset` не указан `%plugin%`, в конец строки добавится `preset-info.plugin`.

`/tportals reload` — Перезагрузить сообщения плагина
