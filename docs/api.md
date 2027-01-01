# Java API

[← Documentation](README.md) · [Русский](ru/api.md)

## Adding the API

**1. `build.gradle.kts`**

Add the dependency alongside Paper API. Match the API version to the plugin version.

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    compileOnly("io.github.truec0der:trueportals-api:2.0.0")
}
```

For an unreleased version, run `./gradlew :api:publishToMavenLocal` in the truePortals project root and add `mavenLocal()` to your plugin’s `repositories`.

**2. `plugin.yml`**

```yaml
name: ExamplePlugin
version: '1.0'
main: example.ExamplePlugin
api-version: '1.18'
depend: [truePortals]
```

## Registering an instruction and a portal

For example, let’s create a portal called `market` and an instruction called `greet`. Players with `market.enter` will receive a message on entry unless they also have `market.skip.welcome`.

<details>
<summary><strong>ExamplePlugin.java</strong> · Full example</summary>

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

        // Register the instruction before truePortals loads the presets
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
        // Specify two opposite corners of the portal
        var region = PortalRegion.builder("world")
                .pos1(10, 64, 10)
                .pos2(11, 66, 10)
                .build();

        var welcome = api.instructions().builder("greet")
                .argument("text", "Hello, %player_name%!")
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

        // Register the portal on the main server thread
        api.portals().register(this, portal);
    }
}
```

</details>

## Instructions

You can now use `greet` in a [preset](portals.md) or call it from your plugin.

**YAML**

`greet text:"Hello, %player_name%!"`

**Java**

`Instruction.builder(greet).argument(text, "Hello!").build()`

| Method | Description |
| --- | --- |
| `run(...)` | Add an instruction string, a built instruction or a Java callback to a group |
| `InstructionAction.appliesTo(context)` | Override to skip the action and its behaviours before the chain is prepared. Defaults to `true`. |
| `onEnter(context -> ...)`<br>`onTick(context -> ...)` | Create a group without an ID. For `onTick`, `context.getPlayer()` returns `null`. |
| `get(...)`<br>`getOptional(...)` | Get the argument value after placeholder substitution |
| `placeholders(false)` | Disable placeholders for an argument |
| `context.resolvePlaceholders(...)` | Replace placeholders in text created in the handler |

Fixed values are parsed once. [Placeholders](placeholders.md) are replaced when the instruction runs, including numeric arguments (for example, `.argument("x", "%player_x%")`).

## Controlling the instruction chain

| Method | What happens after the handler returns |
| --- | --- |
| `context.delay(20)` | Wait 20 server ticks before running the next instruction |
| `context.await(stage)` | Resume on the server thread when the `CompletionStage` succeeds. Failure or cancellation stops the chain. |
| `context.stop()` | Stop the current chain. In `onTick`, each group has its own chain. |

Call one of these methods inside the handler. They do not interrupt the handler itself or change the event cancellation decided before execution.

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

For asynchronous work, pass the stage directly to `context.await(stage)`. Do not block the server thread with `join()` or `get()`. Your plugin owns the operation and its timeout. Reloading truePortals discards the continuation only.

## Portal management · `api.portals()`

| Method | Description |
| --- | --- |
| `getPortal("market")` | Portal snapshot or `null` |
| `getPortals()` | All portals. Pass a `PortalType` to filter or a `Location` to find regions at a point. |
| `setGroupEnabled(...)` | Enable or disable a group |
| `toggleGroup(...)` | Toggle a group and return its new state |
| `unregister(this, "market")` | Remove your portal |
| `unregisterAll(this)` | Remove all portals registered by your plugin |

**Disable the welcome group by ID**

`api.portals().setGroupEnabled("market", PortalTrigger.ENTER, "welcome", false)`

**Toggle the first entry group by number**

`api.portals().toggleGroup("market", PortalTrigger.ENTER, "#1")`

Portal IDs must be unique across presets and plugins. Call `getPortal` again after changing a group or reloading presets.

Group changes are saved immediately in YAML. Portals registered through the API remain in memory after `/tportals reload`. Disabling the plugin that registered them removes its portals and timers.

## Build and publish

| Gradle command | Result |
| --- | --- |
| `./gradlew :api:javadoc` | [API](../api/src/main/java/me/truec0der/trueportals) Javadoc (`api/build/docs/javadoc/index.html`) |
| `./gradlew :api:publishToMavenLocal` | Install the API in your local Maven repository |
| `./gradlew :api:publishToMavenCentral` | Upload the API for validation. Confirm publication in the [Central Portal](https://central.sonatype.com/publishing/deployments). |
