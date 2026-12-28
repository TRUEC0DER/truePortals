package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;

import java.util.List;

import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.STRING;

public final class TitleAction extends InstructionAction {
    private static final InstructionArgument<String> TITLE = STRING.optional("title");
    private static final InstructionArgument<String> SUBTITLE = STRING.optional("subtitle");

    public TitleAction() {
        super("title", List.of(TITLE, SUBTITLE), TitleAction::execute);
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        Player player = context.getPlayer();
        if (player == null) return;

        String title = instruction.getOptional(TITLE).orElse("");
        String subtitle = instruction.getOptional(SUBTITLE).orElse("");

        player.showTitle(
                Title.title(
                        MessageUtil.create(context.resolvePlaceholders(title)),
                        MessageUtil.create(context.resolvePlaceholders(subtitle))
                )
        );
    }
}
