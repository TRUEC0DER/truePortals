package me.truec0der.trueportals.command.subcommand;

import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.command.SubCommand;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import me.truec0der.trueportals.portal.preset.PortalPresetGroup;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public record InfoCommand(ReloadService settings) implements SubCommand {
    @Override
    public String name() {
        return "info";
    }

    @Override
    public List<String> completions(String[] args) {
        if (args.length != 1) return List.of();
        return IntStream.rangeClosed(1, pageCount()).mapToObj(Integer::toString).toList();
    }

    private int pageCount() {
        var state = settings.current();
        int size = state.presets().size();
        return size == 0 ? 0 : 1 + (size - 1) / state.main().getPortalsPerPage();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length > 1) return false;
        var state = settings.current();
        var lang = state.lang();
        int pages = pageCount();
        if (pages == 0) {
            sender.sendMessage(format("empty", Map.of("no-presets", MessageUtil.create(lang.getNoPresets()))));
            return true;
        }

        int page;
        try {
            page = args.length == 0 ? 1 : Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            page = 0;
        }
        if (page < 1 || page > pages) {
            sender.sendMessage(format("invalid-page", Map.of("pages", Component.text(pages))));
            return true;
        }

        int limit = state.main().getPortalsPerPage();
        int start = (page - 1) * limit;
        List<PortalPreset> all = state.presets().getAll();
        int end = start + Math.min(limit, all.size() - start);
        String separator = lang.getPresetSeparator();
        for (int i = start; i < end; i++) {
            if (i > start && !separator.isEmpty()) sender.sendMessage(MessageUtil.create(separator));
            showPreset(sender, all.get(i));
        }
        if (pages > 1) {
            sender.sendMessage(format("pagination", Map.of(
                    "page", Component.text(page), "pages", Component.text(pages),
                    "previous", page > 1 ? pageLink("previous", page - 1) : Component.empty(),
                    "next", page < pages ? pageLink("next", page + 1) : Component.empty())));
        }
        return true;
    }

    private Component pageLink(String key, int page) {
        return MessageUtil.create(settings.current().lang().getPresetInfo(key))
                .clickEvent(ClickEvent.runCommand("/tportals info " + page));
    }

    private void showPreset(CommandSender sender, PortalPreset preset) {
        var lang = settings.current().lang();
        var owner = preset.owner() == null ? settings.getPlugin() : preset.owner();
        String header = lang.getPresetInfo("preset");
        if (!header.contains("%plugin%")) header += lang.getPresetInfo("plugin");
        sender.sendMessage(MessageUtil.create(header, Map.of(
                "preset", Component.text(preset.id()),
                "plugin", Component.text(owner.getName()),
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
