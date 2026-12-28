package me.truec0der.trueportals.command.subcommand;

import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.command.SubCommand;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import me.truec0der.trueportals.portal.preset.PortalPresetGroup;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;

public record InfoCommand(ReloadService settings) implements SubCommand {
    @Override
    public String name() {
        return "info";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length != 0) return false;
        var lang = settings.current().lang();
        List<PortalPreset> all = settings.current().presets().getAll();
        if (all.isEmpty()) {
            sender.sendMessage(format("empty", Map.of("no-presets", MessageUtil.create(lang.getNoPresets()))));
            return true;
        }

        String separator = lang.getPresetSeparator();
        for (int i = 0; i < all.size(); i++) {
            if (i > 0 && !separator.isEmpty()) sender.sendMessage(MessageUtil.create(separator));
            PortalPreset preset = all.get(i);
            sender.sendMessage(format("preset", Map.of(
                    "preset", Component.text(preset.id()),
                    "type", MessageUtil.create(lang.getPresetInfo("types." + preset.type().name())),
                    "type-id", Component.text(preset.type().name()))));
            for (PortalTrigger trigger : PortalTrigger.values()) {
                if (!preset.type().supports(trigger)) continue;
                List<PortalPresetGroup> groups = preset.groups(trigger);
                if (trigger == PortalTrigger.TICK && groups.isEmpty()) continue;
                String labelKey = trigger == PortalTrigger.TICK && preset.tickInterval() == 0
                        ? "on-tick-disabled" : trigger.key();
                Component triggerLabel = MessageUtil.create(lang.getPresetInfo("triggers." + labelKey),
                        Map.of("interval", preset.tickInterval()));
                Component triggerId = Component.text(trigger.key());
                if (groups.isEmpty()) {
                    sender.sendMessage(format("trigger-empty", Map.of(
                            "trigger", triggerLabel, "trigger-id", triggerId,
                            "no-groups", MessageUtil.create(lang.getNoPresetGroups()))));
                    continue;
                }
                sender.sendMessage(format("trigger", Map.of("trigger", triggerLabel, "trigger-id", triggerId)));
                showGroups(sender, groups);
            }
        }
        return true;
    }

    private void showGroups(CommandSender sender, List<PortalPresetGroup> groups) {
        var lang = settings.current().lang();
        for (int i = 0; i < groups.size(); i++) {
            PortalPresetGroup group = groups.get(i);
            Component id = Component.text(group.id());
            Component suffix = group.id().isBlank() ? Component.empty() : format("group-id", Map.of("id", id));
            Component number = Component.text(i + 1);
            Component label = format("group-label", Map.of("number", number, "id", suffix));
            sender.sendMessage(format("group", Map.of(
                    "number", number, "id", id, "group", label,
                    "status", MessageUtil.create(lang.getGroupStatus(group.enabled())),
                    "actions", Component.empty(), "blocked", Component.empty())));
        }
    }

    private Component format(String key, Map<String, Component> placeholders) {
        return MessageUtil.create(settings.current().lang().getPresetInfo(key), placeholders);
    }
}
