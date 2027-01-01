# Java API

[← Документация](README.md) · [English](../api.md)

## Подключение API

**1. Опубликуйте API из корня проекта truePortals или подключите из существующего репозитория**

```shell
./gradlew :api:publishToMavenLocal
```

**2. `build.gradle.kts`**

Добавьте зависимость рядом с Paper API. Версия API соответствует версии плагина.

```kotlin
repositories {
    mavenLocal()
}

dependencies {
    compileOnly("me.truec0der:trueportals-api:2.0.0")
}
```

Версия API соответствует версии плагина. В `plugin.yml` укажите зависимость от truePortals.

```yaml
name: ExamplePlugin
version: '1.0'
main: example.ExamplePlugin
api-version: '1.18'
depend: [truePortals]
```

## Регистрация инструкции и портала

Допустим, нам нужно создать портал `market` и инструкцию `greet`. При входе в портал игрок с правом `market.enter` получит сообщение. Если у него также есть `market.skip.welcome`, сообщение не отправится.

<details>
<summary><strong>ExamplePlugin.java</strong> · Полный пример</summary>

```java
package example;

import me.truec0der.trueportals.TruePortalsAPI;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType;
import me.truec0der.trueportals.api.portal.Portal;
import me.truec0der.trueportals.api.portal.PortalRegion;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExamplePlugin extends JavaPlugin {
    private TruePortalsAPI api;

    @Override
    public void onLoad() {
        api = TruePortalsAPI.get();

        // Регистрируем инструкцию до загрузки пресетов
        var text = InstructionArgumentType.STRING.required("text");
        var greet = InstructionAction.builder("greet")
                .arguments(text)
                .handler((instruction, context) -> {
                    var player = context.getPlayer();
                    if (player != null) player.sendMessage(instruction.get(text));
                })
                .build();

        api.instructions().register(greet);
    }

    @Override
    public void onEnable() {
        // Указываем два противоположных угла портала
        var region = PortalRegion.builder("world")
                .pos1(10, 64, 10)
                .pos2(11, 66, 10)
                .build();

        var welcome = api.instructions().builder("greet")
                .argument("text", "Привет, %player_name%!")
                .build();

        var portal = Portal.builder("market")
                .region(region)
                .onEnter("welcome", group -> group
                        .permission("market.enter")
                        .bypassPermission("market.skip.welcome")
                        .run(welcome)
                        .run(context -> getLogger().info(context.portal().id())))
                .tickInterval(10)
                .onTick("outline", group -> group.run("particle type:END_ROD count:36"))
                .build();

        // Регистрируем портал в основном потоке сервера
        api.portals().register(this, portal);
    }
}
```

</details>

## Инструкции

Теперь `greet` можно использовать как в [пресете](portals.md), так и в коде своего плагина.

**YAML**

`greet text:"Привет, %player_name%!"`

**Java**

`Instruction.builder(greet).argument(text, "Привет!").build()`

| Метод | Описание |
| --- | --- |
| `run(...)` | Добавить в группу строку, готовую инструкцию или Java-обработчик |
| `InstructionAction.appliesTo(context)` | Верните `false`, чтобы исключить инструкцию и её эффекты до подготовки цепочки. По умолчанию `true`. |
| `onEnter(context -> ...)`<br>`onTick(context -> ...)` | Создать группу без ID. В `onTick` метод `context.getPlayer()` возвращает `null`. |
| `get(...)`<br>`getOptional(...)` | Получить значение аргумента после подстановки плейсхолдеров |
| `placeholders(false)` | Отключить плейсхолдеры для аргумента |
| `context.resolvePlaceholders(...)` | Подставить значения в текст, созданный внутри обработчика |

Постоянные значения разбираются один раз. [Плейсхолдеры](placeholders.md) подставляются при выполнении инструкции, в том числе в числовых аргументах (например, `.argument("x", "%player_x%")`).

## Управление цепочкой инструкций

| Метод | Что произойдёт после выхода из обработчика |
| --- | --- |
| `context.delay(20)` | Следующая инструкция выполнится через 20 тиков |
| `context.await(stage)` | После успешного завершения `CompletionStage` цепочка продолжится в основном потоке сервера. При ошибке или отмене цепочка остановится. |
| `context.stop()` | Остановить текущую цепочку. В `onTick` у каждой группы своя цепочка. |

Вызовите один из методов внутри обработчика. Сам обработчик продолжит работу до выхода из него. Решение об отмене игрового события принимается заранее и не меняется.

```java
api.instructions().register(InstructionAction.builder("wait_for_player")
        .handler((instruction, context) -> {
            if (context.getPlayer() == null) {
                context.stop();
                return;
            }
            context.delay(20);
        })
        .build());
```

Для асинхронных операций передавайте `CompletionStage` сразу в `context.await(stage)`. Вызовы `join()` и `get()` могут заблокировать сервер. За саму операцию и её тайм-аут отвечает ваш плагин. Перезагрузка truePortals отменяет только продолжение цепочки.

## Управление порталами · `api.portals()`

| Метод | Описание |
| --- | --- |
| `getPortal("market")` | Данные портала или `null` |
| `getPortals()` | Все порталы. Передайте `PortalType` для отбора по типу или `Location` для поиска регионов в точке. |
| `setGroupEnabled(...)` | Включить или выключить группу |
| `toggleGroup(...)` | Переключить группу и получить её новое состояние |
| `unregister(this, "market")` | Удалить свой портал |
| `unregisterAll(this)` | Удалить все порталы своего плагина |

**Отключить группу приветствия по ID**

`api.portals().setGroupEnabled("market", PortalTrigger.ENTER, "welcome", false)`

**Переключить первую группу входа по номеру**

`api.portals().toggleGroup("market", PortalTrigger.ENTER, "#1")`

ID портала должен быть уникальным среди пресетов и плагинов. После изменения статуса группы или перезагрузки пресетов вызовите `getPortal` повторно.

Статусы групп в YAML сохраняются сразу. Порталы, зарегистрированные через API, остаются в памяти после `/tportals reload`. При отключении плагина, который их зарегистрировал, его порталы и таймеры удаляются.

## Сборка и публикация

| Команда Gradle | Результат |
| --- | --- |
| `./gradlew :api:javadoc` | Сборка Javadoc для [API](../../api/src/main/java/me/truec0der/trueportals) (`api/build/docs/javadoc/index.html`) |
| `./gradlew :api:publish` | Публикация API в `build/maven/` по умолчанию |

Для публикации в удалённый репозиторий укажите в `~/.gradle/gradle.properties` адрес и данные для авторизации.

```properties
truec0derMavenUrl=https://repo.example.com/releases/
truec0derMavenUsername=your-username
truec0derMavenPassword=your-token
```
