# Конфигурация плагина

[← Документация](README.md) · [English](../configuration.md)

**Paper 1.18.2** · **Java 17**

Остановите сервер, поместите `truePortals-2.0.0.jar` в папку `plugins/` и запустите сервер. Проверить статус порталов Незера и Энда можно командой `/tportals info`.

## [config.yml](../../plugin/src/main/resources/config.yml)

```yaml
locale: en # Доступные языки - en / ru
portals-per-page: 3 # Количество порталов на странице в /tportals info (минимум 1)
update:
  check: true # Проверять наличие обновлений при запуске сервера
  auto: false # Скачивать обновления к следующему запуску (требуется check: true)
works:
  players: true # Выполнять инструкции on-enter для игроков
  entities: true # Выполнять инструкции on-enter для остальных сущностей (Незер и Энд)
```

> [!NOTE]
> Если указать `works.players: false`, на игроков также перестанут действовать запреты на вход и перенаправления. Настройки `works` не влияют на `on-activate` и `on-tick`.

## Файлы плагина

| `plugins/truePortals/` | Настройки |
| --- | --- |
| `portal/nether.yml`, `portal/end.yml` | [Пресеты порталов](portals.md) |
| `portal/region.yml.example` | [Пример своего портала](regions.md) |
| `messages/` | [Сообщения плагина](messages.md) |

Для применения изменений выполните `/tportals reload`. При ошибке в файле останутся прежние настройки.

## Обновление с 1.x

При запуске плагин переносит в пресеты разделы `portals`, `activation`, `destinations`, сообщения при активации и заголовки при входе. Существующие пресеты сохраняются. Копии конфига и файла выбранного языка находятся в `plugins/truePortals/backups/legacy-…/`.
