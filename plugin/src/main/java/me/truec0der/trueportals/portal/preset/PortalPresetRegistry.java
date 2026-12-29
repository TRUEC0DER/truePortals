package me.truec0der.trueportals.portal.preset;

import me.truec0der.trueportals.api.portal.PortalDefinition;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.api.portal.PortalType;
import me.truec0der.trueportals.instruction.InstructionParser;
import org.bukkit.plugin.Plugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public final class PortalPresetRegistry {
    private final Path directory;
    private final InstructionParser parser;
    private final Map<String, PortalPreset> presets = new TreeMap<>();
    private final Map<String, List<PortalPreset>> regionsByWorld = new HashMap<>();
    private final Map<PortalType, String> vanilla = new EnumMap<>(PortalType.class);

    public PortalPresetRegistry(Path directory, InstructionParser parser) {
        this(directory, parser, List.of());
    }

    public PortalPresetRegistry(Path directory, InstructionParser parser, List<PortalPreset> previous) {
        this.directory = directory;
        this.parser = parser;
        load();
        for (PortalPreset preset : previous) {
            if (preset.owner() != null) add(preset);
        }
        indexRegions();
    }

    private void add(PortalPreset preset) {
        if (presets.putIfAbsent(preset.id(), preset) != null) {
            throw new IllegalArgumentException("Duplicate portal ID '" + preset.id() + "'");
        }
    }

    public PortalPreset register(Plugin owner, PortalDefinition portal) {
        if (!owner.isEnabled()) throw new IllegalStateException("Portal owner is disabled");
        PortalPreset preset = PortalPreset.create(owner, portal, parser);
        add(preset);
        indexRegions();
        return preset;
    }

    public boolean unregister(Plugin owner, String id) {
        PortalPreset preset = find(id);
        if (owner == null || preset == null || preset.owner() != owner) return false;
        presets.remove(id);
        indexRegions();
        return true;
    }

    public List<String> unregisterAll(Plugin owner) {
        if (owner == null) throw new IllegalArgumentException("Missing portal owner");
        var ids = presets.values().stream().filter(preset -> preset.owner() == owner).map(PortalPreset::id).toList();
        ids.forEach(presets::remove);
        if (!ids.isEmpty()) indexRegions();
        return ids;
    }

    public PortalPreset vanilla(PortalType type) {
        String id = vanilla.get(type);
        return id == null ? null : presets.get(id);
    }

    public List<PortalPreset> regions(String world) {
        return regionsByWorld.getOrDefault(world, List.of());
    }

    private void indexRegions() {
        regionsByWorld.clear();
        for (PortalPreset preset : presets.values()) {
            if (preset.region() != null) {
                regionsByWorld.computeIfAbsent(preset.region().world(), world -> new ArrayList<>()).add(preset);
            }
        }
        regionsByWorld.replaceAll((world, regions) -> List.copyOf(regions));
    }

    public PortalPreset find(String id) {
        return presets.get(id);
    }

    public int size() {
        return presets.size();
    }

    public List<PortalPreset> getAll() {
        return List.copyOf(presets.values());
    }

    private void load() {
        try (var files = Files.newDirectoryStream(Files.createDirectories(directory), "*.yml")) {
            for (Path file : files) {
                PortalPreset preset = new PortalPresetConfig(file, parser).preset();
                if (preset.type() != PortalType.REGION) {
                    String previous = vanilla.putIfAbsent(preset.type(), preset.id());
                    if (previous != null) {
                        throw new IllegalArgumentException(file + ": " + preset.type() + " already configured by " + previous);
                    }
                }
                add(preset);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read portal presets in " + directory, e);
        }
    }

    public boolean changeGroup(String presetId, PortalTrigger trigger, String groupId, String operation) {
        PortalPreset current = find(presetId);
        if (current == null) throw new IllegalArgumentException("Unknown portal preset '" + presetId + "'");

        if (current.owner() != null) {
            int index = current.groupIndex(trigger, groupId);
            boolean previous = current.groups(trigger).get(index).enabled();
            boolean enabled = resolveEnabled(operation, previous);
            if (enabled != previous) {
                presets.put(presetId, current.withGroupEnabled(trigger, index, enabled));
                indexRegions();
            }
            return enabled;
        }

        Path file = directory.resolve(current.id() + ".yml");
        PortalPresetConfig config = new PortalPresetConfig(file, parser);
        PortalPreset disk = config.preset();
        if (disk.type() != current.type()) {
            throw new IllegalArgumentException(file + ": Portal type changed on disk. Run /tportals reload first.");
        }

        List<PortalPresetGroup> groups = disk.groups(trigger);
        int index = disk.groupIndex(trigger, groupId);
        boolean wasEnabled = groups.get(index).enabled();
        boolean enabled = resolveEnabled(operation, wasEnabled);

        try {
            if (enabled != wasEnabled) config.setGroupEnabled(trigger, index, enabled);
        } catch (IOException e) {
            throw new IllegalArgumentException(file + ": " + e.getMessage(), e);
        }
        presets.put(disk.id(), config.preset());
        if (disk.type() == PortalType.REGION) indexRegions();
        return enabled;
    }

    private boolean resolveEnabled(String operation, boolean wasEnabled) {
        return switch (operation.toLowerCase(Locale.ROOT)) {
            case "enable" -> true;
            case "disable" -> false;
            case "toggle" -> !wasEnabled;
            default -> throw new IllegalArgumentException("Unknown group operation '" + operation + "'");
        };
    }
}
