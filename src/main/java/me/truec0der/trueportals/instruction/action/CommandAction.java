package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionAction;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.instruction.argument.InstructionArgumentType;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.List;

public final class CommandAction extends InstructionAction {
    public CommandAction() {
        super("command", List.of(
                InstructionArgument.required("line", InstructionArgumentType.STRING),
                InstructionArgument.optional("as", InstructionArgumentType.COMMAND_SENDER)
        ), CommandAction::execute);
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        String line = context.resolvePlaceholders(instruction.get("line", String.class)).strip();
        if (line.startsWith("/")) line = line.substring(1).strip();
        if (line.isEmpty()) return;

        CommandSender sender = "player".equals(instruction.get("as", String.class))
                ? context.getPlayer()
                : Bukkit.getConsoleSender();
        if (sender != null) Bukkit.dispatchCommand(sender, line);
    }
}
