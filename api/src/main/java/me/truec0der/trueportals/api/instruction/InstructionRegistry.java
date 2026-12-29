package me.truec0der.trueportals.api.instruction;

import org.jetbrains.annotations.Nullable;

public interface InstructionRegistry {
    void register(InstructionAction action);

    @Nullable InstructionAction getAction(String key);

    default Instruction.Builder builder(String key) {
        var action = getAction(key);
        if (action == null) throw new IllegalArgumentException("Unknown instruction '" + key + "'");
        return Instruction.builder(action);
    }
}
