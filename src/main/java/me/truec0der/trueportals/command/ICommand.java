package me.truec0der.trueportals.command;

import net.kyori.adventure.audience.Audience;
import org.bukkit.command.CommandSender;

import java.util.List;

public interface ICommand {
    String getName();

    String getRegex();

    default String getUsage() {
        return null;
    }

    default List<String> getCompletions(String[] args) {
        return List.of();
    }

    String getPermission();

    boolean execute(CommandSender sender, Audience audience, String[] args);
}
