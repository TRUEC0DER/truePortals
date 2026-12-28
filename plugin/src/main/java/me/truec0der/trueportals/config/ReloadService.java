package me.truec0der.trueportals.config;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.instruction.InstructionParser;
import me.truec0der.trueportals.portal.PortalTicker;
import me.truec0der.trueportals.portal.preset.PortalPresetRegistry;
import org.bukkit.plugin.Plugin;

import java.nio.file.Files;
import java.nio.file.Path;

@RequiredArgsConstructor
public final class ReloadService {
    public record State(MainConfig main, LangConfig lang, PortalPresetRegistry presets) {}

    private final Plugin plugin;
    private final InstructionParser parser;
    private final PortalTicker ticker;
    private volatile State current;

    public State current() {
        return current;
    }

    public boolean changeGroup(String id, PortalTrigger trigger, String group, String operation) {
        PortalPresetRegistry presets = current.presets();
        boolean enabled = presets.changeGroup(id, trigger, group, operation);
        ticker.update(presets.find(id));
        return enabled;
    }

    public void reload() {
        MainConfig main = new MainConfig(plugin);
        LangConfig lang = new LangConfig(plugin, main.getLocale());
        if (current == null) new LegacyConfigMigration(plugin, parser, main, lang).migrate();

        Path directory = plugin.getDataFolder().toPath().resolve("portal");
        if (Files.notExists(directory)) {
            plugin.saveResource("portal/nether.yml", false);
            plugin.saveResource("portal/end.yml", false);
            plugin.saveResource("portal/region.yml.example", false);
        }

        PortalPresetRegistry presets = new PortalPresetRegistry(directory, parser);
        main.saveDefaults();
        lang.saveDefaults();
        current = new State(main, lang, presets);
        ticker.reload(presets.getAll());
    }
}
