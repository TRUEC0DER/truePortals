package me.truec0der.trueportals.config.configs;

import me.truec0der.trueportals.config.ConfigHolder;
import me.truec0der.trueportals.config.PortalPresets.Group;
import me.truec0der.trueportals.config.PortalPresets.Preset;
import me.truec0der.trueportals.config.PortalPresets.Trigger;
import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionParser;
import org.bukkit.World.Environment;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PortalPresetConfig extends ConfigHolder {
    private final String id;
    private final InstructionParser parser;
    private Preset preset;

    public PortalPresetConfig(Path file, InstructionParser parser) {
        super(file.toFile());
        String name = file.getFileName().toString();
        this.id = name.substring(0, name.length() - ".yml".length());
        this.parser = parser;
        reload();
    }

    public Preset preset() {
        return preset;
    }

    public void setGroupEnabled(Trigger trigger, int index, boolean enabled) throws IOException {
        String path = "actions." + trigger.key();
        var groups = new ArrayList<>(getConfig().getMapList(path));
        var group = new LinkedHashMap<Object, Object>(groups.get(index));
        group.put("enabled", enabled);
        groups.set(index, group);
        getConfig().set(path, groups);
        init();
        saveChecked();
    }

    @Override
    public void init() {
        Environment type = switch (getConfig().getString("type", "")) {
            case "NETHER" -> Environment.NETHER;
            case "END", "THE_END" -> Environment.THE_END;
            default -> throw new IllegalArgumentException("Expected type NETHER or END");
        };
        var actions = getConfig().getConfigurationSection("actions");
        if (actions == null) throw new IllegalArgumentException("Missing actions section");

        Map<Trigger, List<Group>> groupsByTrigger = new EnumMap<>(Trigger.class);
        for (String key : actions.getKeys(false)) {
            Trigger trigger = Trigger.fromKey(key);
            if (!(actions.get(key) instanceof List<?> groups)) {
                throw new IllegalArgumentException(key + " must be a list of groups");
            }
            groupsByTrigger.put(trigger, parseGroups(trigger, groups));
        }
        preset = new Preset(id, type, Map.copyOf(groupsByTrigger));
    }

    private List<Group> parseGroups(Trigger trigger, List<?> groups) {
        List<Group> parsed = new ArrayList<>();
        for (int index = 0; index < groups.size(); index++) {
            String at = trigger.key() + "[" + index + "]";
            if (!(groups.get(index) instanceof Map<?, ?> group)) throw new IllegalArgumentException(at + " must be a group");
            String groupId = group.containsKey("id") ? String.valueOf(group.get("id")) : "";
            if (group.containsKey("id")) at += " (" + groupId + ")";
            Object flag = group.containsKey("enabled") ? group.get("enabled") : true;
            if (!(flag instanceof Boolean enabled)) {
                throw new IllegalArgumentException(at + ".enabled must be true or false");
            }
            if (!(group.get("run") instanceof List<?> lines)) throw new IllegalArgumentException(at + ".run must be a list");
            parsed.add(new Group(groupId, enabled, parseInstructions(lines, at)));
        }
        return List.copyOf(parsed);
    }

    private List<Instruction> parseInstructions(List<?> lines, String at) {
        List<Instruction> instructions = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            try {
                if (!(lines.get(i) instanceof String line)) throw new IllegalArgumentException("Expected an instruction string");
                instructions.add(parser.parseOrThrow(line));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(at + ".run[" + i + "]: " + e.getMessage(), e);
            }
        }
        return List.copyOf(instructions);
    }
}
