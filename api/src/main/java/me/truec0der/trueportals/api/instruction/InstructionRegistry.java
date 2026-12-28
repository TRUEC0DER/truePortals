package me.truec0der.trueportals.api.instruction;

import org.jetbrains.annotations.Nullable;

public interface InstructionRegistry {
    void register(InstructionAction action);

    @Nullable InstructionAction getAction(String key);
}
