package me.truec0der.trueportals.instruction;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionBehaviour;
import me.truec0der.trueportals.api.instruction.InstructionContext;

import java.util.List;
import java.util.logging.Logger;

public record InstructionChain(List<Instruction> instructions, boolean cancelEvent) {
    private static final Logger LOGGER = Logger.getLogger("truePortals");
    public static final InstructionChain EMPTY = new InstructionChain(List.of(), false);

    public InstructionChain {
        instructions = List.copyOf(instructions);
    }

    public static InstructionChain prepare(List<Instruction> instructions) {
        if (instructions.isEmpty()) return EMPTY;

        boolean cancelEvent = false;
        for (int i = 0; i < instructions.size(); i++) {
            InstructionAction action = instructions.get(i).getAction();
            if (action.hasBehaviour(InstructionBehaviour.CANCEL_EVENT)) cancelEvent = true;
            if (action.hasBehaviour(InstructionBehaviour.STOP_CHAIN)) {
                return new InstructionChain(instructions.subList(0, i), cancelEvent);
            }
        }
        return new InstructionChain(instructions, cancelEvent);
    }

    public void execute(InstructionContext context) {
        for (Instruction instruction : instructions) {
            InstructionAction action = instruction.getAction();
            try {
                action.getHandler().accept(instruction, context);
            } catch (Instruction.ResolutionException e) {
                LOGGER.warning(context.portal().id() + "." + context.trigger().key()
                        + ": Skipping '" + action.getKey() + "': " + e.getMessage());
            }
        }
    }
}
