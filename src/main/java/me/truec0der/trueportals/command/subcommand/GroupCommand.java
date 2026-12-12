package me.truec0der.trueportals.command.subcommand;

import me.truec0der.trueportals.command.SubCommand;
import me.truec0der.trueportals.config.PortalPresets;
import me.truec0der.trueportals.config.configs.LangConfig;
import me.truec0der.trueportals.config.PortalPresets.Trigger;
import me.truec0der.trueportals.config.PortalPresets.Preset;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public record GroupCommand(PortalPresets presets, LangConfig lang) implements SubCommand {
    private static final List<String> OPERATIONS = List.of("enable", "disable", "toggle");

    @Override
    public String name() {
        return "group";
    }

    @Override
    public List<String> completions(String[] args) {
        if (args.length == 1) return presets.getAll().stream().map(Preset::id).toList();
        Preset preset = presets.find(args[0]);
        if (preset == null) return List.of();
        if (args.length == 2) {
            return Arrays.stream(Trigger.values())
                    .filter(trigger -> !preset.groups(trigger).isEmpty())
                    .map(Trigger::key)
                    .toList();
        }
        if (args.length == 4) return OPERATIONS;
        if (args.length != 3) return List.of();

        try {
            var groups = preset.groups(Trigger.fromKey(args[1].toLowerCase(Locale.ROOT)));
            List<String> ids = new ArrayList<>();
            for (int i = 0; i < groups.size(); i++) {
                String id = groups.get(i).id();
                boolean useNumber = id.isBlank() || id.matches("#[1-9][0-9]*") || id.chars().anyMatch(Character::isWhitespace);
                ids.add(useNumber ? "#" + (i + 1) : id);
            }
            return ids;
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Trigger trigger = args.length == 4 ? Arrays.stream(Trigger.values())
                .filter(value -> value.key().equalsIgnoreCase(args[1])).findFirst().orElse(null) : null;
        if (trigger == null || !OPERATIONS.contains(args[3].toLowerCase(Locale.ROOT))) {
            sender.sendMessage(MessageUtil.create(lang.getPresetGuide("group-usage")));
            return true;
        }
        try {
            boolean enabled = presets.changeGroup(args[0], trigger, args[2], args[3]);
            sender.sendMessage(Component.text(args[0] + " / " + trigger.key() + " / " + args[2] + " » ")
                    .append(MessageUtil.create(lang.getGroupStatus(enabled))));
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Component.text(e.getMessage()));
        }
        return true;
    }
}
