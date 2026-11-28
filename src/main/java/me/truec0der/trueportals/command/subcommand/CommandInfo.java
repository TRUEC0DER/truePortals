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

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class CommandInfo implements ICommand {
    private final PortalPresets presets;
    private final LangConfig lang;

    @Override
    public String getName() {
        return "info";
    }

    @Override
    public String getRegex() {
        return "";
    }

    @Override
    public String getPermission() {
        return "trueportals.commands.info";
    }

    @Override
    public boolean execute(CommandSender sender, Audience audience, String[] args) {
        List<Preset> all = presets.getAll();
        if (all.isEmpty()) {
            audience.sendMessage(format("empty", Map.of("no-presets", MessageUtil.create(lang.getNoPresets()))));
            return true;
        }

        String separator = lang.getPresetSeparator();
        for (int i = 0; i < all.size(); i++) {
            if (i > 0 && !separator.isEmpty()) audience.sendMessage(MessageUtil.create(separator));
            Preset preset = all.get(i);
            audience.sendMessage(format("preset", Map.of(
                    "preset", Component.text(preset.id()),
                    "type", MessageUtil.create(lang.getPresetInfo("types." + preset.type().name())),
                    "type-id", Component.text(preset.type().name()))));
            for (Trigger trigger : Trigger.values()) {
                List<Group> groups = preset.groups(trigger);
                Component triggerLabel = MessageUtil.create(lang.getPresetInfo("triggers." + trigger.key()));
                Component triggerId = Component.text(trigger.key());
                if (groups.isEmpty()) {
                    audience.sendMessage(format("trigger-empty", Map.of(
                            "trigger", triggerLabel, "trigger-id", triggerId,
                            "no-groups", MessageUtil.create(lang.getNoPresetGroups()))));
                    continue;
                }
                audience.sendMessage(format("trigger", Map.of("trigger", triggerLabel, "trigger-id", triggerId)));
                showGroups(audience, groups);
            }
        }
        return true;
    }

    private void showGroups(Audience audience, List<Group> groups) {
        for (int i = 0; i < groups.size(); i++) {
            Group group = groups.get(i);
            Component id = Component.text(group.id());
            Component suffix = group.id().isBlank() ? Component.empty() : format("group-id", Map.of("id", id));
            Component number = Component.text(i + 1);
            Component label = format("group-label", Map.of("number", number, "id", suffix));
            audience.sendMessage(format("group", Map.of(
                    "number", number, "id", id, "group", label,
                    "status", MessageUtil.create(lang.getGroupStatus(group.enabled())),
                    "actions", Component.empty(), "blocked", Component.empty())));
        }
    }

    private Component format(String key, Map<String, Component> placeholders) {
        return MessageUtil.create(lang.getPresetInfo(key), placeholders);
    }
}
