package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionAction;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.instruction.argument.InstructionArgumentType;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;

import java.util.List;

public final class TitleAction extends InstructionAction {
    public TitleAction() {
        super("title", List.of(
                InstructionArgument.optional("title", InstructionArgumentType.STRING),
                InstructionArgument.optional("subtitle", InstructionArgumentType.STRING)
        ), TitleAction::execute);
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        Player player = context.getPlayer();
        if (player == null) return;

        String title = instruction.getOptional("title", String.class).orElse("");
        String subtitle = instruction.getOptional("subtitle", String.class).orElse("");

        player.showTitle(
                Title.title(
                        MessageUtil.create(context.resolvePlaceholders(title)),
                        MessageUtil.create(context.resolvePlaceholders(subtitle))
                )
        );
    }
}
