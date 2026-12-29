package me.truec0der.trueportals.portal.preset;

import me.truec0der.trueportals.api.instruction.Instruction;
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
        return new PortalPreset(id, type, region, interval, groupsByTrigger);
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
            String permission = parsePermission(group, trigger, at);
            if (!(group.get("run") instanceof List<?> lines)) throw new IllegalArgumentException(at + ".run must be a list");
            parsed.add(new PortalPresetGroup(groupId, enabled, permission, parseInstructions(lines, at)));
        }
        return List.copyOf(parsed);
    }

    private String parsePermission(Map<?, ?> group, PortalTrigger trigger, String at) {
        if (!group.containsKey("permission")) return null;
        if (trigger == PortalTrigger.TICK) {
            throw new IllegalArgumentException(at + ".permission cannot be used on a timer without a player");
        }
        if (!(group.get("permission") instanceof String permission) || permission.isEmpty()
                || permission.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException(at + ".permission must be a non-empty permission name without spaces");
        }
        return permission;
    }

    private List<Instruction> parseInstructions(List<?> lines, String at) {
        List<Instruction> instructions = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            try {
                if (!(lines.get(i) instanceof String line)) throw new IllegalArgumentException("Expected an instruction string");
                Instruction instruction = parser.parseOrThrow(line);
                instruction.getAction().validate(instruction, type);
                instructions.add(instruction);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(at + ".run[" + i + "]: " + e.getMessage(), e);
            }
        }
        return instructions;
    }
}
