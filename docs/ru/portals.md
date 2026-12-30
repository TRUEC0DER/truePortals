# Пресеты порталов

[← Документация](README.md) · [English](../portals.md)

Пресеты порталов находятся в папке `plugins/truePortals/portal/`. Название файла без `.yml` — ID портала.

| Файл | Тип | Область действия |
| --- | --- | --- |
| [nether.yml](../../plugin/src/main/resources/portal/nether.yml) | `NETHER` | Все порталы Незера |
| [end.yml](../../plugin/src/main/resources/portal/end.yml) | `END` | Все порталы Энда |
| [region.yml.example](regions.md) | `REGION` | Заданный регион |

В каждом пресете есть группы, в которых находятся [инструкции](instructions.md). Группы и инструкции выполняются по порядку сверху вниз.

| Событие | Описание |
| --- | --- |
| `on-activate` | При зажигании портала Незера или установке ока Края в пустую рамку |
| `on-enter` | При попытке телепортации через портал или входе игрока в регион |
| `on-tick` | Раз в указанный [интервал](regions.md) для каждого пресета |

## Изменение точки телепортации

Допустим, при входе в портал Незера игрока нужно телепортировать в мир `hub`. Для этого изменим `on-enter` в `nether.yml`.

```yaml
type: NETHER # Тип портала (NETHER / END / REGION)
actions:
  on-enter:
    - id: deny-entry # ID группы для команды /tportals group
      enabled: false # Отключаем запрет на вход
      bypass-permission: trueportals.except.portal
      run:
        - 'title title:"<red>Портал закрыт"'
        - 'cancel-and-stop' # Отменить телепортацию и пропустить следующие группы

    - id: redirect
      enabled: true # Включаем перенаправление
      bypass-permission: trueportals.except.destination
      run:
        - 'destination world:hub x:12.5 y:72 z:-8.5'
```

Укажите загруженный мир и безопасные координаты, затем выполните `/tportals reload`. Для порталов Энда настройки те же, только в `end.yml` (`type: END`).

Если `enabled` не указан, группа включена по умолчанию.

### Если обе группы включены

- Без [прав обхода](commands.md) игрок увидит «Портал закрыт». После `cancel-and-stop` группа `redirect` не выполнится.
- С правом `trueportals.except.portal` игрок попадёт в `hub`.
- Если у него есть ещё и `trueportals.except.destination`, сработает обычная телепортация.
