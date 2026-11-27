package me.truec0der.trueportals.instruction;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class InstructionArgument {
    private final String key;
    private final InstructionArgumentType type;
    private final boolean required;

    public InstructionArgument(String key, InstructionArgumentType type) {
        this(key, type, true);
    }

    public static InstructionArgument required(String key, InstructionArgumentType type) {
        return new InstructionArgument(key, type, true);
    }

    public static InstructionArgument optional(String key, InstructionArgumentType type) {
        return new InstructionArgument(key, type, false);
    }
}
