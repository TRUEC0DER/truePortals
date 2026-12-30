# Свои порталы

[← Документация](README.md) · [English](../regions.md)

В папке `plugins/truePortals/portal/` создайте копию [region.yml.example](../../plugin/src/main/resources/portal/region.yml.example). Назовите её, например, `gate.yml`. В таком случае ID портала будет `gate`.

## `gate.yml`

```yaml
type: REGION
region:
  world: world # Название мира
  pos1: [10, 64, 10] # Первый угол региона (X, Y, Z)
  pos2: [11, 66, 10] # Противоположный угол (X, Y, Z)

tick-interval: 10 # Интервал в тиках (по умолчанию 20, для отключения укажите 0)
actions:
  on-tick: # Каждые 10 тиков
    - id: outline
      run:
        - 'particle type:END_ROD count:36' # Показать границы региона частицами
  on-enter: # При входе игрока в регион
    - id: welcome
      run:
        - 'message text:"<light_purple>Добро пожаловать, %player_name%!"'
```

Укажите целые координаты блоков в любом порядке и выполните `/tportals reload`. Оба угла входят в регион (в примере 2 × 3 × 1 блока).

Игрок зашёл в регион или телепортировался в него — сообщение отправилось один раз. Чтобы получить его повторно, нужно выйти из региона и зайти снова. У своих порталов нет `on-activate`.

## Телепортация при входе

Добавим `destination` в группу `welcome`. Точку телепортации укажем за пределами региона.

```yaml
run:
  - 'message text:"<light_purple>Добро пожаловать, %player_name%!"'
  - 'destination world:hub x:12.5 y:72 z:-8.5'
```

## Таймер · `on-tick`

| `tick-interval` | Частота при 20 TPS |
| --- | --- |
| `20` (по умолчанию) | Раз в секунду |
| `10` | Дважды в секунду |
| `0` | Таймер отключён, вход работает |

Таймер работает, даже если в регионе никого нет. Отрицательные значения недопустимы. Можно использовать [частицы](instructions.md) и команды от консоли с [плейсхолдерами портала](placeholders.md).

**Отключить частицы у этого портала**

```text
/tportals group gate on-tick outline disable
```
