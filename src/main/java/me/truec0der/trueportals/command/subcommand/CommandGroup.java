package me.truec0der.trueportals.command.subcommand;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.command.ICommand;
import me.truec0der.trueportals.config.PortalPresets;
import me.truec0der.trueportals.config.PortalPresets.Group;
import me.truec0der.trueportals.config.PortalPresets.Preset;
import me.truec0der.trueportals.config.PortalPresets.Trigger;
import me.truec0der.trueportals.config.configs.LangConfig;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@RequiredArgsConstructor
public class CommandGroup implements ICommand {
    private final PortalPresets presets;
    private final LangConfig lang;

    @Override
    public String getName() {
        return "group";
    }

    @Override
    public String getRegex() {
        return "(?i)\\S+\\s+(?:on-enter|on-activate)\\s+\\S+\\s+(?:enable|disable|toggle)";
    }

    @Override
    public String getUsage() {
        return lang.getPresetGuide("group-usage");
    }

    @Override
    public String getPermission() {
        return "trueportals.commands.group";
    }

    @Override
    public List<String> getCompletions(String[] args) {
        if (args.length == 1) return presets.getAll().stream().map(Preset::id).toList();
        Preset preset = presets.find(args[0]);
        if (preset == null) return List.of();
        if (args.length == 2) {
            return Arrays.stream(Trigger.values())
                    .filter(trigger -> !preset.groups(trigger).isEmpty())
                    .map(Trigger::key)
                    .toList();
        }
        if (args.length == 4) return List.of("enable", "disable", "toggle");
        if (args.length != 3) return List.of();

        try {
            List<Group> groups = preset.groups(Trigger.fromKey(args[1].toLowerCase(Locale.ROOT)));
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
    public boolean execute(CommandSender sender, Audience audience, String[] args) {
        try {
            Trigger trigger = Trigger.fromKey(args[1].toLowerCase(Locale.ROOT));
            boolean enabled = presets.changeGroup(args[0], trigger, args[2], args[3]);
            audience.sendMessage(Component.text(args[0] + " / " + trigger.key() + " / " + args[2] + " » ")
                    .append(MessageUtil.create(lang.getGroupStatus(enabled))));
        } catch (IllegalArgumentException e) {
            audience.sendMessage(Component.text(e.getMessage()));
        }
        return true;
    }
}
