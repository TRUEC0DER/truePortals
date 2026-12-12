package me.truec0der.trueportals.config;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.instruction.InstructionParser;
import me.truec0der.trueportals.portal.preset.PortalPresetRegistry;
import org.bukkit.plugin.Plugin;

import java.nio.file.Files;
import java.nio.file.Path;

@RequiredArgsConstructor
public final class ReloadService {
    public record State(MainConfig main, LangConfig lang, PortalPresetRegistry presets) {}

    private final Plugin plugin;
    private final InstructionParser parser;
    private volatile State current;

    public State current() {
        return current;
    }

    public void reload() {
        MainConfig main = new MainConfig(plugin);
        LangConfig lang = new LangConfig(plugin, main.getLocale());
        Path directory = plugin.getDataFolder().toPath().resolve("portal");
        if (Files.notExists(directory)) {
            plugin.saveResource("portal/nether.yml", false);
            plugin.saveResource("portal/end.yml", false);
        }

        PortalPresetRegistry presets = new PortalPresetRegistry(directory, parser);
        main.saveDefaults();
        lang.saveDefaults();
        current = new State(main, lang, presets);
    }
}
