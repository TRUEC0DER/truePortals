package me.truec0der.trueportals.command.subcommand;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import me.truec0der.trueportals.command.ICommand;
import me.truec0der.trueportals.config.configs.LangConfig;
import me.truec0der.trueportals.interfaces.service.plugin.PluginReloadService;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.audience.Audience;
import org.bukkit.command.CommandSender;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommandReload implements ICommand {
    LangConfig langConfig;
    PluginReloadService pluginReloadService;

    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public String getRegex() {
        return "";
    }

    @Override
    public String getPermission() {
        return "trueportals.commands.reload";
    }

    public boolean execute(CommandSender sender, Audience audience, String[] args) {
        try {
            pluginReloadService.reload();
        } catch (IllegalArgumentException e) {
            sender.sendMessage(e.getMessage());
            return true;
        }
        audience.sendMessage(MessageUtil.create(langConfig.getReloadInfo()));
        return true;
    }
}
