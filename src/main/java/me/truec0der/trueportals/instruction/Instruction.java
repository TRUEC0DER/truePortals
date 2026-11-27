package me.truec0der.trueportals.instruction;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.Optional;

@AllArgsConstructor
@Getter
public class Instruction {
    private InstructionAction action;
    private Map<String, Object> parsedArguments;

    public <T> T get(String key, Class<T> type) {
        Object value = parsedArguments.get(key);
        if (value == null) return null;
        return type.cast(value);
    }

    public <T> Optional<T> getOptional(String key, Class<T> type) {
        Object value = parsedArguments.get(key);
        if (value == null) return Optional.empty();
        return Optional.of(type.cast(value));
    }
}