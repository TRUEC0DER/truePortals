package me.truec0der.trueportals.portal.preset;

import me.truec0der.trueportals.api.portal.PortalGroup;
import me.truec0der.trueportals.api.portal.PortalRegion;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.api.portal.PortalType;
import me.truec0der.trueportals.config.ConfigHolder;
import me.truec0der.trueportals.instruction.InstructionParser;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PortalPresetConfig extends ConfigHolder {
    private final String id;
    private final PortalType type;
    private final InstructionParser parser;
    private PortalPreset preset;

    public PortalPresetConfig(Path file, InstructionParser parser) {
        super(file);
        String name = file.getFileName().toString();
        this.id = name.substring(0, name.length() - ".yml".length());
        this.parser = parser;
        try {
            type = PortalType.fromKey(config.getString("type", ""));
            preset = parse();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(file + ": " + e.getMessage(), e);
        }
    }

    public PortalPreset preset() {
        return preset;
    }

    public void setGroupEnabled(PortalTrigger trigger, int index, boolean enabled) throws IOException {
        String path = "actions." + trigger.key();
        var groups = new ArrayList<>(config.getMapList(path));
        var group = new LinkedHashMap<Object, Object>(groups.get(index));
        group.put("enabled", enabled);
        groups.set(index, group);
        config.set(path, groups);
        preset = parse();
        save();
    }

    private PortalPreset parse() {
        PortalRegion region = type == PortalType.REGION ? parseRegion() : null;
        if (!(config.get("tick-interval", 20) instanceof Integer interval) || interval < 0) {
            throw new IllegalArgumentException("tick-interval must be a positive integer in server ticks or 0 to disable ticking");
        }
        var actions = config.getConfigurationSection("actions");
        if (actions == null) throw new IllegalArgumentException("Missing actions section");

        Map<PortalTrigger, List<PortalPresetGroup>> groupsByTrigger = new EnumMap<>(PortalTrigger.class);
        for (String key : actions.getKeys(false)) {
            PortalTrigger trigger = PortalTrigger.fromKey(key);
            if (trigger == null) throw new IllegalArgumentException("Unknown portal trigger '" + key + "'");
            if (!type.supports(trigger)) throw new IllegalArgumentException(type + " does not support " + key);
            if (!(actions.get(key) instanceof List<?> groups)) {
                throw new IllegalArgumentException(key + " must be a list of groups");
            }
            groupsByTrigger.put(trigger, parseGroups(trigger, groups));
        }
        return new PortalPreset(id, type, region, interval, groupsByTrigger, null);
    }

    private PortalRegion parseRegion() {
        if (!config.isString("region.world")) throw new IllegalArgumentException("Expected a world name in region.world");
        String world = config.getString("region.world");
        int[] pos1 = coordinates("region.pos1");
        int[] pos2 = coordinates("region.pos2");
        return new PortalRegion(world, pos1[0], pos1[1], pos1[2], pos2[0], pos2[1], pos2[2]);
    }

    private int[] coordinates(String path) {
        List<?> values = config.getList(path);
        if (values == null || values.size() != 3 || !(values.get(0) instanceof Integer x)
                || !(values.get(1) instanceof Integer y) || !(values.get(2) instanceof Integer z)) {
            throw new IllegalArgumentException(path + " must contain three block coordinates [x, y, z]");
        }
        return new int[]{x, y, z};
    }

    private List<PortalPresetGroup> parseGroups(PortalTrigger trigger, List<?> groups) {
        List<PortalPresetGroup> parsed = new ArrayList<>();
        for (int index = 0; index < groups.size(); index++) {
            String at = trigger.key() + "[" + index + "]";
            if (!(groups.get(index) instanceof Map<?, ?> group)) throw new IllegalArgumentException(at + " must be a group");
            String groupId = group.containsKey("id") ? String.valueOf(group.get("id")) : "";
            if (group.containsKey("id")) at += " (" + groupId + ")";
            Object flag = group.containsKey("enabled") ? group.get("enabled") : true;
            if (!(flag instanceof Boolean enabled)) {
                throw new IllegalArgumentException(at + ".enabled must be true or false");
            }
            var definition = PortalGroup.builder(groupId)
                    .enabled(enabled)
                    .permission(permission(group, "permission", at))
                    .bypassPermission(permission(group, "bypass-permission", at));
            if (!(group.get("run") instanceof List<?> lines)) throw new IllegalArgumentException(at + ".run must be a list");
            for (int i = 0; i < lines.size(); i++) {
                if (!(lines.get(i) instanceof String line)) {
                    throw new IllegalArgumentException(at + ".run[" + i + "]: Expected an instruction string");
                }
                definition.run(line);
            }
            parsed.add(PortalPresetGroup.parse(definition.build(), type, trigger, parser, at));
        }
        return List.copyOf(parsed);
    }

    private String permission(Map<?, ?> group, String key, String at) {
        if (!group.containsKey(key)) return null;
        if (group.get(key) instanceof String value) return value;
        throw new IllegalArgumentException(at + "." + key + " must be a permission name");
    }
}
