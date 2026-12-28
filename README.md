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

Configure Nether, End and region presets in `plugins/truePortals/portal/`. The [region example](plugin/src/main/resources/portal/region.yml.example) shows how to outline a portal with particles using `on-tick` and `tick-interval`. Use `/tportals info` to see active groups and timer intervals.

Add `permission: trueportals.vip` alongside `id` in an `on-enter` or `on-activate` group to run it only for players with that permission. Everyone else skips the group.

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

import java.util.List;

public final class ExamplePlugin extends JavaPlugin {
    private TruePortalsAPI api;

    @Override
    public void onLoad() {
        api = TruePortalsAPI.get();
        var text = InstructionArgumentType.STRING.required("text");
        api.instructions().register(new InstructionAction("greet", List.of(text), (instruction, context) -> {
            var player = context.getPlayer();
            if (player != null) player.sendMessage(context.resolvePlaceholders(instruction.get(text)));
        }));
    }

    public void openNether() {
        api.portals().setGroupEnabled("nether", PortalTrigger.ENTER, "deny-entry", false);
    }
}
```

Use `api.portals()` on the server thread from `onEnable()` onwards. Use `getPortal(id)` for a single portal or `getPortals()` for all portals. Pass a `PortalType` or `Location` to filter by type or find regions at a point. Query again after a reload or group change to get a fresh snapshot.

Group changes are saved immediately. `toggleGroup` returns the new state. Both methods accept a group ID or a number such as `#1`.

### Maven publishing

Run `./gradlew :api:publish` to publish only the API as `me.truec0der:trueportals-api:<version>`. The API and plugin share the version in `plugin.json`. The default repository is `build/maven/`.

For remote publishing, set these properties in your user-level `~/.gradle/gradle.properties` and run the same command.

```properties
truec0derMavenUrl=https://repo.example.com/releases/
truec0derMavenUsername=your-username
truec0derMavenPassword=your-token
```

## Plugin demonstration

([Watch the video](https://www.youtube.com/watch?v=euz5S4DFFE0))

[![Modrinth](https://i.imgur.com/LIgYCO1.png "Modrinth")](https://modrinth.com/plugin/trueportals "Modrinth") [![SpigotMC](https://i.imgur.com/ouQmGYB.png "SpigotMC")](https://www.spigotmc.org/resources/trueportals-managing-the-availability-of-nether-and-end-portals.114881/ "SpigotMC")
