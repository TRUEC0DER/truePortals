package me.truec0der.trueportals.command.subcommand;

import me.truec0der.trueportals.command.SubCommand;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.util.MessageUtil;
import org.bukkit.command.CommandSender;

public record HelpCommand(ReloadService settings) implements SubCommand {
    @Override
    public String name() {
        return "help";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length != 0) return false;
        sender.sendMessage(MessageUtil.create(settings.current().lang().getHelpInfo()));
        return true;
    }
}
