[![truePortals Banner](https://cdn.modrinth.com/data/tkD1yHlW/images/81ea1b8de45e645b958dafb59185948664e9109f.png "truePortals")](https://github.com/TRUEC0DER/truePortals "truePortals")

## About

**truePortals** - Plugin for managing portals.

## Features

- Disable and enable nether or end portals
- Changing the portals destination
- Hex colors support by Adventure Kyori ([Formatting guide](https://docs.advntr.dev/minimessage/format.html))
- Customizable
- Multi language support

### Portal presets

Configure Nether, End and region presets in `plugins/truePortals/portal/`. Set `pos1` and `pos2` to opposite block corners in either order. The [region example](plugin/src/main/resources/portal/region.yml.example) shows how to outline a portal with particles using `on-tick` and `tick-interval`.

Use `/tportals info [page]` to see each portal's plugin, groups and timer interval. Set `portals-per-page` in `config.yml` to change the default of 3.

In an `on-enter` or `on-activate` group, set `permission` to require a permission or `bypass-permission` to skip the whole group for players who have it. If a player has both, the group is skipped. Keep redirects in a separate group if the message should still appear.

Existing presets need explicit bypass permissions. The default [Nether](plugin/src/main/resources/portal/nether.yml) and [End](plugin/src/main/resources/portal/end.yml) presets show how to configure them.

Use `destination world:world x:%player_x% y:100 z:%player_z%` to keep the player's block X and Z. If a placeholder returns an invalid number, truePortals logs a warning and continues with the next instruction. The original teleport stays cancelled.

[Discord](https://discord.gg/ZEkU4R9ZYY) | [Wiki](https://github.com/TRUEC0DER/truePortals/wiki)

## Development

The `plugin` module contains the Paper implementation and resources. The `api` module exposes portals, groups and custom instructions.

Set plugin metadata, Java and Paper versions, and Modrinth options in `plugin.json`. Run `./gradlew build` to build the deployable JAR in `build/libs/` or `./gradlew runServer` to start the local Paper server. To use enhanced hot swap, enable `java.allow_enhanced_hotswap` and install a matching JetBrains Runtime.

### Using the API

Add `compileOnly("me.truec0der:trueportals-api:<version>")` alongside Paper API and `depend: [truePortals]` in your `plugin.yml`. The plugin includes the API at runtime.

Get the API with `TruePortalsAPI.get()` in `onLoad()` and register custom instructions before truePortals loads presets. This example adds `greet text:"Hello %player_name%"`.

```java
import me.truec0der.trueportals.TruePortalsAPI;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExamplePlugin extends JavaPlugin {
    private TruePortalsAPI api;

    @Override
    public void onLoad() {
        api = TruePortalsAPI.get();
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

    public void openNether() {
        api.portals().setGroupEnabled("nether", PortalTrigger.ENTER, "deny-entry", false);
    }
}
```

All argument types support placeholders by default. Pass a template by name, e.g. `.argument("x", "%player_x%")`. Static values are parsed once. Templates are resolved and parsed before each handler call, so `get` and `getOptional` return typed values. Use `.placeholders(false)` to disable substitution. Use `context.resolvePlaceholders(...)` for text created inside the handler.

Use `Instruction.builder(greet).argument(text, "Hello!").build()` with a typed argument, or look up a registered action by name as shown below. Named values use the same parsers as YAML.

Use `api.portals()` on the server thread from `onEnable()` onwards. Use `getPortal(id)` for a single portal or `getPortals()` for all portals. Pass a `PortalType` or `Location` to filter by type or find regions at a point. Query again after a reload or group change to get a fresh snapshot.

`setGroupEnabled` and `toggleGroup` accept a group ID or a number such as `#1`. `toggleGroup` returns the new state. Changes to file presets are saved immediately.

### Registering a region portal

Call `api.portals().register` in `onEnable()` or later. Each `run` adds instructions or Java code to the same group, in order.

```java
var region = PortalRegion.builder("world")
        .pos1(10, 64, 10)
        .pos2(15, 70, 15)
        .build();

var welcome = api.instructions().builder("greet")
        .argument("text", "Hello %player_name%!")
        .build();

var arena = Portal.builder("arena")
        .region(region)
        .onEnter("welcome", group -> group
                .permission("arena.join")
                .bypassPermission("arena.skip.welcome")
                .run(welcome)
                .run(context -> {
                    var player = context.getPlayer();
                    if (player != null) player.setFallDistance(0);
                }))
        .tickInterval(10)
        .onTick("outline", group -> group.run("particle type:END_ROD count:36"))
        .build();

api.portals().register(this, arena);
```

Use `.onEnter(context -> ...)` or `.onTick(context -> ...)` for a single handler. Each call adds an unnamed group. Ticks have no player. Set `tickInterval(0)` to disable them.

Portal IDs must be unique across files and plugins. Registered portals and their group settings stay in memory across `/tportals reload` until the owner plugin is disabled. To remove them earlier, call `api.portals().unregister(this, "arena")` or `api.portals().unregisterAll(this)`.

### Maven publishing

Run `./gradlew :api:publish` to publish API as `me.truec0der:trueportals-api:<version>`. The API and plugin share the version in `plugin.json`. The default repository is `build/maven/`.

For remote publishing, set these properties in your user-level `~/.gradle/gradle.properties` and run the same command.

```properties
truec0derMavenUrl=https://repo.example.com/releases/
truec0derMavenUsername=your-username
truec0derMavenPassword=your-token
```

## Plugin demonstration

([Watch the video](https://www.youtube.com/watch?v=euz5S4DFFE0))

[![Modrinth](https://i.imgur.com/LIgYCO1.png "Modrinth")](https://modrinth.com/plugin/trueportals "Modrinth") [![SpigotMC](https://i.imgur.com/ouQmGYB.png "SpigotMC")](https://www.spigotmc.org/resources/trueportals-managing-the-availability-of-nether-and-end-portals.114881/ "SpigotMC")
