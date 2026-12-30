[![truePortals Banner](https://cdn.modrinth.com/data/tkD1yHlW/images/81ea1b8de45e645b958dafb59185948664e9109f.png "truePortals")](https://github.com/TRUEC0DER/truePortals "truePortals")

# truePortals

A Paper plugin for managing Nether, End and custom portals.

**[Documentation](docs/README.md)** · **[Документация](docs/ru/README.md)** · [Discord](https://discord.gg/ZEkU4R9ZYY) · [Report a bug](https://github.com/TRUEC0DER/truePortals/issues)

## Features

| Feature | Description |
| --- | --- |
| [Portal presets](docs/portals.md) | Control portal activation, entry and destinations |
| [Custom portals](docs/regions.md) | Set the region boundaries and display particles along the edges |
| [Instructions](docs/instructions.md) | Send messages, display titles and run commands |
| [Text formatting](https://docs.papermc.io/adventure/minimessage/format/) | MiniMessage and [PlaceholderAPI](docs/placeholders.md) support |
| [Plugin messages](docs/messages.md) | English and Russian translations |
| [Java API](docs/api.md) | Register portals and instructions from other plugins |

[Installation](docs/configuration.md) · [Commands and permissions](docs/commands.md) · [Watch the demo](https://www.youtube.com/watch?v=euz5S4DFFE0)

## Development

| Gradle command | Result |
| --- | --- |
| `./gradlew build` | Build the plugin (`build/libs/`) |
| `./gradlew runServer` | Start a local Paper server |
| `./gradlew :api:publishToMavenLocal` | Publish the API to Maven Local |

On Windows use `.\gradlew.bat`. Plugin settings, Java and Paper versions are specified in [plugin.json](plugin.json). Enhanced hot swap requires JetBrains Runtime and `java.allow_enhanced_hotswap`.

---

[![Modrinth](https://i.imgur.com/LIgYCO1.png "Modrinth")](https://modrinth.com/plugin/trueportals "Modrinth") [![SpigotMC](https://i.imgur.com/ouQmGYB.png "SpigotMC")](https://www.spigotmc.org/resources/trueportals-managing-the-availability-of-nether-and-end-portals.114881/ "SpigotMC")
