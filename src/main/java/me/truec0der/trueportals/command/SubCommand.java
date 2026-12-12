package me.truec0der.trueportals.command;

import org.bukkit.command.CommandSender;

import java.util.List;

public interface SubCommand {
    String name();

    default String permission() {
        return "trueportals.commands." + name();
    }

    default List<String> completions(String[] args) {
        return List.of();
    }

    boolean execute(CommandSender sender, String[] args);
}
