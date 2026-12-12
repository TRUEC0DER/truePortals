package me.truec0der.trueportals.instruction;

import lombok.Getter;

import java.util.Map;
import java.util.Optional;

@Getter
public final class Instruction {
    private final InstructionAction action;
    private final Map<String, Object> parsedArguments;

    public Instruction(InstructionAction action, Map<String, Object> parsedArguments) {
        this.action = action;
        this.parsedArguments = Map.copyOf(parsedArguments);
    }

    public <T> T get(String key, Class<T> type) {
        return type.cast(parsedArguments.get(key));
    }

    public <T> Optional<T> getOptional(String key, Class<T> type) {
        return Optional.ofNullable(get(key, type));
    }
}
