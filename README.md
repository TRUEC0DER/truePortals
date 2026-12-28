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

Configure Nether, End and region presets in `plugins/truePortals/portal/`. The [region example](src/main/resources/portal/region.yml.example) shows how to outline a portal with particles using `on-tick` and `tick-interval`. Use `/tportals info` to see active groups and timer intervals.

Add `permission: trueportals.vip` alongside `id` in an `on-enter` or `on-activate` group to run it only for players with that permission. Everyone else skips the group.

[Discord](https://discord.gg/ZEkU4R9ZYY) | [Wiki](https://github.com/TRUEC0DER/truePortals/wiki)

## Development

Set plugin metadata, Java and Paper versions, and Modrinth options in `plugin.json`. Run `./gradlew build` to build the deployable JAR in `build/libs/` or `./gradlew runServer` to start the local Paper server. To use enhanced hot swap, enable `java.allow_enhanced_hotswap` and install a matching JetBrains Runtime.

## Plugin demonstration

([Watch the video](https://www.youtube.com/watch?v=euz5S4DFFE0))

[![Modrinth](https://i.imgur.com/LIgYCO1.png "Modrinth")](https://modrinth.com/plugin/trueportals "Modrinth") [![SpigotMC](https://i.imgur.com/ouQmGYB.png "SpigotMC")](https://www.spigotmc.org/resources/trueportals-managing-the-availability-of-nether-and-end-portals.114881/ "SpigotMC")
