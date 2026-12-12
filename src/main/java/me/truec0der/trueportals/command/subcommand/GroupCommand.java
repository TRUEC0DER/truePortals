package me.truec0der.trueportals.command.subcommand;

import me.truec0der.trueportals.command.SubCommand;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.portal.PortalTrigger;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public record GroupCommand(ReloadService settings) implements SubCommand {
    private static final List<String> OPERATIONS = List.of("enable", "disable", "toggle");

    @Override
    public String name() {
        return "group";
    }

    @Override
    public List<String> completions(String[] args) {
        var presets = settings.current().presets();
        if (args.length == 1) return presets.getAll().stream().map(PortalPreset::id).toList();
        PortalPreset preset = presets.find(args[0]);
        if (preset == null) return List.of();
        if (args.length == 2) {
            return Arrays.stream(PortalTrigger.values())
                    .filter(trigger -> !preset.groups(trigger).isEmpty())
                    .map(PortalTrigger::key)
                    .toList();
        }
        if (args.length == 4) return OPERATIONS;
        if (args.length != 3) return List.of();

        PortalTrigger trigger = PortalTrigger.fromKey(args[1].toLowerCase(Locale.ROOT));
        return trigger == null ? List.of() : preset.groupSelectors(trigger);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        var state = settings.current();
        var lang = state.lang();
        PortalTrigger trigger = args.length == 4 ? PortalTrigger.fromKey(args[1].toLowerCase(Locale.ROOT)) : null;
        if (trigger == null || !OPERATIONS.contains(args[3].toLowerCase(Locale.ROOT))) {
            sender.sendMessage(MessageUtil.create(lang.getPresetGuide("group-usage")));
            return true;
        }
        try {
            boolean enabled = state.presets().changeGroup(args[0], trigger, args[2], args[3]);
            sender.sendMessage(Component.text(args[0] + " / " + trigger.key() + " / " + args[2] + " » ")
                    .append(MessageUtil.create(lang.getGroupStatus(enabled))));
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Component.text(e.getMessage()));
        }
        return true;
    }
}
