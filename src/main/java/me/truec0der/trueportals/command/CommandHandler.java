package me.truec0der.trueportals.command;

import me.truec0der.trueportals.command.subcommand.CommandHelp;
import me.truec0der.trueportals.command.subcommand.CommandGroup;
import me.truec0der.trueportals.command.subcommand.CommandInfo;
import me.truec0der.trueportals.command.subcommand.CommandReload;
import me.truec0der.trueportals.config.PortalPresets;
import me.truec0der.trueportals.config.configs.LangConfig;
import me.truec0der.trueportals.interfaces.service.plugin.PluginReloadService;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.audience.Audience;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class CommandHandler implements CommandExecutor, TabCompleter {
    private final PluginReloadService pluginReloadService;
    private final LangConfig langConfig;
    private final CommandManager commandManager;

    public CommandHandler(PluginReloadService pluginReloadService, LangConfig langConfig, PortalPresets presets) {
        this.pluginReloadService = pluginReloadService;

        this.langConfig = langConfig;

        this.commandManager = new CommandManager();

        initCommands(presets);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Audience audience = sender;
        String commandName = args.length == 0 ? "help" : args[0];
        String[] slicedArgs = args.length > 0 ? Arrays.copyOfRange(args, 1, args.length) : new String[0];

        List<ICommand> foundCommands = commandManager.findCommandsByName(commandName);

        for (ICommand commandObject : foundCommands) {
            if (!Pattern.matches(commandObject.getRegex(), String.join(" ", slicedArgs))) continue;
            if (!sender.hasPermission(commandObject.getPermission())) {
                audience.sendMessage(MessageUtil.create(langConfig.getNotPerms()));
                return true;
            }
            return executeCommand(commandObject, sender, audience, slicedArgs);
        }

        String usage = foundCommands.isEmpty() ? null : foundCommands.get(0).getUsage();
        audience.sendMessage(MessageUtil.create(usage == null ? langConfig.getNeedCorrectArgs() : usage));
        return true;
    }

    private boolean executeCommand(ICommand command, CommandSender sender, Audience audience, String[] args) {
        return command.execute(sender, audience, args);
    }

    private void initCommands(PortalPresets presets) {
        commandManager.addCommand(new CommandReload(langConfig, pluginReloadService));
        commandManager.addCommand(new CommandHelp(langConfig));
        commandManager.addCommand(new CommandGroup(presets, langConfig));
        commandManager.addCommand(new CommandInfo(presets, langConfig));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 0) return List.of();
        List<String> completions;
        if (args.length == 1) {
            completions = commandManager.getCommandNamesForSender(sender);
        } else {
            String[] arguments = Arrays.copyOfRange(args, 1, args.length);
            completions = commandManager.findCommandsByName(args[0]).stream()
                    .filter(cmd -> sender.hasPermission(cmd.getPermission()))
                    .flatMap(cmd -> cmd.getCompletions(arguments).stream())
                    .toList();
        }
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        return completions.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(prefix)).distinct()
                .collect(Collectors.toList());
    }
}
