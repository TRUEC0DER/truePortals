package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionAction;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.instruction.argument.InstructionArgumentType;
import me.truec0der.trueportals.util.MessageUtil;
import org.bukkit.entity.Player;

import java.util.List;

public final class MessageAction extends InstructionAction {
    public MessageAction() {
        super("message", List.of(
                InstructionArgument.required("text", InstructionArgumentType.STRING)
        ), MessageAction::execute);
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        Player player = context.getPlayer();
        if (player == null) return;

        String text = context.resolvePlaceholders(instruction.get("text", String.class));
        player.sendMessage(MessageUtil.create(text));
    }
}
