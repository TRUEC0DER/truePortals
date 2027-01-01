package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.api.portal.PortalType;

import java.util.List;

import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.INTEGER;

public final class DelayAction extends InstructionAction {
    private static final InstructionArgument<Integer> TICKS = INTEGER.required("ticks");

    public DelayAction() {
        super("delay", List.of(TICKS), (instruction, context) -> context.delay(instruction.get(TICKS)));
    }

    @Override
    public void validate(Instruction instruction, PortalType type) {
        if (instruction.get(TICKS) < 0) throw new IllegalArgumentException("delay ticks cannot be negative");
    }
}
