package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.List;

import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.STRING;

public final class CommandAction extends InstructionAction {
    private static final InstructionArgument<String> LINE = STRING.required("line");
    private static final InstructionArgument<String> AS =
            new InstructionArgumentType<>(String.class, CommandAction::parseSender).optional("as");

    public CommandAction() {
        super("command", List.of(LINE, AS), CommandAction::execute);
    }

    private static String parseSender(String value) {
        if (!value.equals("console") && !value.equals("player")) {
            throw new IllegalArgumentException("expected 'console' or 'player'");
        }
        return value;
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        String line = context.resolvePlaceholders(instruction.get(LINE)).strip();
        if (line.startsWith("/")) line = line.substring(1).strip();
        if (line.isEmpty()) return;

        CommandSender sender = "player".equals(instruction.get(AS))
                ? context.getPlayer()
                : Bukkit.getConsoleSender();
        if (sender != null) Bukkit.dispatchCommand(sender, line);
    }
}
