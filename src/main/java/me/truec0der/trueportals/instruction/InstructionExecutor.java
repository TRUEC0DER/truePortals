package me.truec0der.trueportals.instruction;

import java.util.List;
import java.util.function.Consumer;

public final class InstructionExecutor {
    public void execute(List<Instruction> instructions, InstructionContext context, Consumer<Runnable> dispatch) {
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

        if (end == 0) return;
        List<Instruction> reachable = instructions.subList(0, end);
        dispatch.accept(() -> {
            for (Instruction instruction : reachable) {
                instruction.getAction().getHandler().accept(instruction, context);
            }
        });
    }
}
