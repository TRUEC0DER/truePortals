package me.truec0der.trueportals.api.instruction;

import lombok.Getter;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;

import java.util.Map;
import java.util.Optional;

public final class Instruction {
    @Getter
    private final InstructionAction action;
    private final Map<String, Object> parsedArguments;

    public Instruction(InstructionAction action, Map<String, Object> parsedArguments) {
        this.action = action;
        this.parsedArguments = Map.copyOf(parsedArguments);
    }

    public <T> T get(InstructionArgument<T> argument) {
        return argument.type().cast(parsedArguments.get(argument.key()));
    }

    public <T> Optional<T> getOptional(InstructionArgument<T> argument) {
        return Optional.ofNullable(get(argument));
    }
}
