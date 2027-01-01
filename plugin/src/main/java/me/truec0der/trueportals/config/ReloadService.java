package me.truec0der.trueportals.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.api.portal.PortalDefinition;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.instruction.InstructionParser;
import me.truec0der.trueportals.portal.PortalScheduler;
import me.truec0der.trueportals.portal.preset.PortalPresetRegistry;
import org.bukkit.plugin.Plugin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RequiredArgsConstructor
public final class ReloadService {
    public record State(MainConfig main, LangConfig lang, PortalPresetRegistry presets) {}

    @Getter
    private final Plugin plugin;
    private final InstructionParser parser;
    @Getter
    private final PortalScheduler scheduler;
    private volatile State current;

    public State current() {
        return current;
    }

    public void register(Plugin owner, PortalDefinition portal) {
        scheduler.update(current.presets().register(owner, portal));
    }

    public boolean unregister(Plugin owner, String id) {
        if (!current.presets().unregister(owner, id)) return false;
        scheduler.remove(id);
        return true;
    }

    public void unregisterAll(Plugin owner) {
        current.presets().unregisterAll(owner).forEach(scheduler::remove);
    }

    public boolean changeGroup(String id, PortalTrigger trigger, String group, String operation) {
        PortalPresetRegistry presets = current.presets();
        boolean enabled = presets.changeGroup(id, trigger, group, operation);
        scheduler.update(presets.find(id));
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

        var presets = new PortalPresetRegistry(directory, parser, current == null ? List.of() : current.presets().getAll());
        main.saveDefaults();
        lang.saveDefaults();
        current = new State(main, lang, presets);
        scheduler.reload(presets.getAll());
    }
}
