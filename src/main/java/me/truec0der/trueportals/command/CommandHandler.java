package me.truec0der.trueportals.command;

import me.truec0der.trueportals.command.subcommand.GroupCommand;
import me.truec0der.trueportals.command.subcommand.HelpCommand;
import me.truec0der.trueportals.command.subcommand.InfoCommand;
import me.truec0der.trueportals.command.subcommand.ReloadCommand;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CommandHandler implements TabExecutor {
    private final ReloadService settings;
    private final Map<String, SubCommand> commands = new LinkedHashMap<>();

    public CommandHandler(ReloadService settings) {
        this.settings = settings;
        register(new ReloadCommand(settings));
        register(new HelpCommand(settings));
        register(new GroupCommand(settings));
        register(new InfoCommand(settings));
    }

    private void register(SubCommand command) {
        commands.put(command.name(), command);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        SubCommand subCommand = commands.get(name);
        if (subCommand != null && !sender.hasPermission(subCommand.permission())) {
            sender.sendMessage(MessageUtil.create(settings.current().lang().getNotPerms()));
            return true;
        }

        String[] arguments = args.length == 0 ? args : Arrays.copyOfRange(args, 1, args.length);
        if (subCommand == null || !subCommand.execute(sender, arguments)) {
            sender.sendMessage(MessageUtil.create(settings.current().lang().getNeedCorrectArgs()));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 0) return List.of();
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        if (args.length == 1) {
            return commands.values().stream()
                    .filter(sub -> sender.hasPermission(sub.permission()))
                    .map(SubCommand::name)
                    .filter(name -> name.startsWith(prefix))
                    .toList();
        }

        SubCommand subCommand = commands.get(args[0].toLowerCase(Locale.ROOT));
        if (subCommand == null || !sender.hasPermission(subCommand.permission())) return List.of();
        return subCommand.completions(Arrays.copyOfRange(args, 1, args.length)).stream()
                .filter(value -> value.toLowerCase(Locale.ROOT).startsWith(prefix))
                .toList();
    }
}
