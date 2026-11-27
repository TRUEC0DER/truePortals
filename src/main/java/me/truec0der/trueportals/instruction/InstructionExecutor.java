package me.truec0der.trueportals.instruction;

import org.bukkit.entity.Player;

import java.util.List;

public final class InstructionExecutor {
    public void execute(List<Instruction> instructions, InstructionContext context) {
        int end = instructions.size();
        boolean cancelEvent = false;

        for (int i = 0; i < instructions.size(); i++) {
            InstructionAction action = instructions.get(i).getAction();

            if (action.hasBehaviour(InstructionBehaviour.CANCEL_EVENT)) {
                cancelEvent = true;
            }

            if (action.hasBehaviour(InstructionBehaviour.STOP_CHAIN)) {
                end = i;
                break;
            }
        }

        if (cancelEvent) {
            context.cancelOriginalEvent();
        }

        for (int i = 0; i < end; i++) {
            executeAction(instructions.get(i), context.getPlayer());
        }
    }

    private void executeAction(Instruction instruction, Player player) {
        instruction.getAction().getHandler().accept(instruction, player);
    }
}
