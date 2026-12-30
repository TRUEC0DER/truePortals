# Команды и права плагина

[← Документация](README.md) · [English](../commands.md)

| Команда | Описание | Право |
| --- | --- | --- |
| `/tportals [help]` | Справка | `trueportals.commands.help` |
| `/tportals info [страница]` | Порталы, плагины, группы и таймеры | `trueportals.commands.info` |
| `/tportals group` | Пример команды или смена статуса группы | `trueportals.commands.group` |
| `/tportals reload` | Перезагрузка настроек, сообщений и пресетов | `trueportals.commands.reload` |

Вместо `/tportals` можно использовать `/trueportals`. Для подсказок нажмите Tab. `/tportals info 2` — открыть вторую страницу списка порталов.

## Управление группами

```text
/tportals group <портал> <событие> <группа> <enable|disable|toggle>
```

| Действие | Команда |
| --- | --- |
| Запретить вход в порталы Незера | `/tportals group nether on-enter deny-entry enable` |
| Снова разрешить вход | `/tportals group nether on-enter deny-entry disable` |
| Запретить зажигание порталов Незера | `/tportals group nether on-activate deny-activate enable` |
| Запретить установку ока Края в рамку портала | `/tportals group end on-activate deny-activate enable` |
| Переключить статус первой группы в `on-enter` | `/tportals group end on-enter #1 toggle` |

Для порталов Энда замените `nether` на `end`. Используйте ID группы или её номер (`#1`, `#2`) из `/tportals info`.

Статус группы сразу сохраняется в файле пресета. Для [порталов из API](api.md) изменения остаются в памяти при `/tportals reload`.

## Стандартные права обхода

| Право | Группа | Что пропускает игрок |
| --- | --- | --- |
| `trueportals.except.portal` | `deny-entry` | Запрет входа в Незер и Энд |
| `trueportals.except.portal.nether` | `deny-activate` | Запрет активации порталов Незера |
| `trueportals.except.portal.end` | `deny-activate` | Запрет активации порталов Энда |
| `trueportals.except.destination` | `redirect` | Перенаправление |

- `trueportals.commands.*` — Все команды плагина
- `trueportals.except.*` — Все стандартные права обхода
- `trueportals.*` — Все перечисленные права

> [!NOTE]
> **У операторов сервера эти права есть по умолчанию.**

## Права группы

Пример для раздела `actions` в [пресете портала](portals.md).

```yaml
on-enter:
  - id: welcome
    permission: market.enter # Право на выполнение группы
    bypass-permission: market.skip.welcome # Право на обход группы
    run:
      - 'message text:"Добро пожаловать, %player_name%!"'
```

Если у игрока есть оба права, плагин пропустит всю группу, в том числе отправку сообщения. Остальные группы проверяются как обычно. Оба параметра необязательны. В `on-tick` указывать их нельзя.
