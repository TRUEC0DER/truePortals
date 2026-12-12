package me.truec0der.trueportals.instruction.argument;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class InstructionArgument {
    private final String key;
    private final InstructionArgumentType type;
    private final boolean required;

    public static InstructionArgument required(String key, InstructionArgumentType type) {
        return new InstructionArgument(key, type, true);
    }

    public static InstructionArgument optional(String key, InstructionArgumentType type) {
        return new InstructionArgument(key, type, false);
    }
}
