package me.truec0der.trueportals.config;

import me.truec0der.trueportals.config.configs.PortalPresetConfig;
import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionParser;
import org.bukkit.World.Environment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

public final class PortalPresets {
    public enum Trigger {
        ACTIVATE("on-activate"), ENTER("on-enter");

        private final String key;

        Trigger(String key) {
            this.key = key;
        }

        public String key() {
            return key;
        }

        public static Trigger fromKey(String key) {
            for (Trigger trigger : values()) {
                if (trigger.key.equals(key)) return trigger;
            }
            throw new IllegalArgumentException("Unknown portal trigger '" + key + "'");
        }
    }

    public record Group(String id, boolean enabled, List<Instruction> instructions) {}

    public record Preset(String id, Environment type, Map<Trigger, List<Group>> groups) {
        public List<Group> groups(Trigger trigger) {
            return groups.getOrDefault(trigger, List.of());
        }

        public List<Instruction> chain(Trigger trigger) {
            return chain(trigger, group -> true);
        }

        public List<Instruction> chain(Trigger trigger, Predicate<Group> canRun) {
            return groups(trigger).stream()
                    .filter(Group::enabled)
                    .filter(canRun)
                    .flatMap(group -> group.instructions().stream())
                    .toList();
        }
    }

    private final Path directory;
    private final InstructionParser parser;
    private Map<Environment, Preset> presets = new EnumMap<>(Environment.class);

    public PortalPresets(Path directory, InstructionParser parser) {
        this.directory = directory;
        this.parser = parser;
    }

    public Preset get(Environment type) {
        return presets.get(type);
    }

    public List<Preset> getAll() {
        return presets.values().stream().sorted(Comparator.comparing(Preset::id)).toList();
    }

    public Preset find(String id) {
        return presets.values().stream().filter(preset -> preset.id().equals(id)).findFirst().orElse(null);
    }

    public void reload() {
        Map<Environment, Preset> loaded = new EnumMap<>(Environment.class);
        try (var files = Files.newDirectoryStream(Files.createDirectories(directory), "*.yml")) {
            for (Path file : files) {
                Preset preset = read(file).preset();
                Preset previous = loaded.putIfAbsent(preset.type(), preset);
                if (previous != null) {
                    throw new IllegalArgumentException(file + ": " + preset.type() + " already configured by " + previous.id());
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read portal presets in " + directory, e);
        }
        presets = loaded;
    }

    public boolean changeGroup(String presetId, Trigger trigger, String groupId, String operation) {
        Preset current = find(presetId);
        if (current == null) throw new IllegalArgumentException("Unknown portal preset '" + presetId + "'");

        Path file = directory.resolve(current.id() + ".yml");
        PortalPresetConfig config = read(file);
        Preset disk = config.preset();
        if (disk.type() != current.type()) {
            throw new IllegalArgumentException(file + ": Portal type changed on disk. Run /tportals reload first.");
        }

        List<Group> groups = disk.groups(trigger);
        int index = findGroup(groups, groupId, trigger);
        boolean wasEnabled = groups.get(index).enabled();
        boolean enabled = switch (operation.toLowerCase(Locale.ROOT)) {
            case "enable" -> true;
            case "disable" -> false;
            case "toggle" -> !wasEnabled;
            default -> throw new IllegalArgumentException("Unknown group operation '" + operation + "'");
        };

        try {
            if (enabled != wasEnabled) config.setGroupEnabled(trigger, index, enabled);
        } catch (IOException e) {
            throw new IllegalArgumentException(file + ": " + e.getMessage(), e);
        }
        presets.put(disk.type(), config.preset());
        return enabled;
    }

    private PortalPresetConfig read(Path file) {
        try {
            return new PortalPresetConfig(file, parser);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(file + ": " + e.getMessage(), e);
        }
    }

    private static int findGroup(List<Group> groups, String id, Trigger trigger) {
        boolean numbered = id.matches("#[1-9][0-9]*");
        int found = -1;
        for (int i = 0; i < groups.size(); i++) {
            String selector = numbered ? "#" + (i + 1) : groups.get(i).id();
            if (!id.equals(selector)) continue;
            if (found >= 0) {
                throw new IllegalArgumentException("Duplicate group ID '" + id + "'. Use its number from /tportals info.");
            }
            found = i;
        }
        if (found >= 0) return found;
        throw new IllegalArgumentException("Unknown group '" + id + "' in " + trigger.key);
    }
}
