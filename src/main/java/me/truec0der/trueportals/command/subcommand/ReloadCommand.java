package me.truec0der.trueportals.command.subcommand;

import me.truec0der.trueportals.command.SubCommand;
import me.truec0der.trueportals.config.configs.LangConfig;
import me.truec0der.trueportals.interfaces.service.plugin.PluginReloadService;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

public record ReloadCommand(PluginReloadService settings, LangConfig lang) implements SubCommand {
    @Override
    public String name() {
        return "reload";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length != 0) return false;
        try {
            settings.reload();
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Component.text(e.getMessage()));
            return true;
        }
        sender.sendMessage(MessageUtil.create(lang.getReloadInfo()));
        return true;
    }
}
