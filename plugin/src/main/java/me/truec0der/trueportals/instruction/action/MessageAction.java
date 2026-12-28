package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.util.MessageUtil;
import org.bukkit.entity.Player;

import java.util.List;

import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.STRING;

public final class MessageAction extends InstructionAction {
    private static final InstructionArgument<String> TEXT = STRING.required("text");

    public MessageAction() {
        super("message", List.of(TEXT), MessageAction::execute);
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        Player player = context.getPlayer();
        if (player == null) return;

        String text = context.resolvePlaceholders(instruction.get(TEXT));
        player.sendMessage(MessageUtil.create(text));
    }
}
