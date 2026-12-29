package me.truec0der.trueportals.api.instruction;

import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Instruction {
    private final InstructionAction action;
    private final Map<String, Object> parsedArguments;

    public static Builder builder(InstructionAction action) {
        return new Builder(action);
    }

    public Instruction(InstructionAction action, Map<String, Object> parsedArguments) {
        this.action = action;
        for (var entry : parsedArguments.entrySet()) {
            var argument = action.getArgument(entry.getKey());
            if (argument == null) throw new IllegalArgumentException("Unknown argument '" + entry.getKey() + "'");
            if (!argument.type().isInstance(entry.getValue())) {
                throw new IllegalArgumentException("Expected " + argument.type().getSimpleName() + " for '" + argument.key() + "'");
            }
        }
        this.parsedArguments = Map.copyOf(parsedArguments);
        for (var argument : action.getRequiredArguments()) {
            if (!this.parsedArguments.containsKey(argument.key())) {
                throw new IllegalArgumentException("Missing required argument '" + argument.key() + "'");
            }
        }
    }

    public InstructionAction getAction() {
        return action;
    }

    public <T> T get(InstructionArgument<T> argument) {
        return argument.type().cast(parsedArguments.get(argument.key()));
    }

    public <T> Optional<T> getOptional(InstructionArgument<T> argument) {
        return Optional.ofNullable(get(argument));
    }

    public static final class Builder {
        private final InstructionAction action;
        private final Map<String, Object> values = new HashMap<>();

        private Builder(InstructionAction action) {
            this.action = Objects.requireNonNull(action);
        }

        public <T> Builder argument(InstructionArgument<T> argument, T value) {
            if (!argument.equals(action.getArgument(argument.key()))) {
                throw new IllegalArgumentException("Argument '" + argument.key() + "' does not belong to " + action.getKey());
            }
            return put(argument.key(), value);
        }

        public Builder argument(String key, String value) {
            var argument = action.getArgument(key);
            if (argument == null) throw new IllegalArgumentException("Unknown argument '" + key + "'");
            return put(key, argument.parse(value));
        }

        private Builder put(String key, Object value) {
            if (values.putIfAbsent(key, Objects.requireNonNull(value)) != null) {
                throw new IllegalArgumentException("Duplicate argument '" + key + "'");
            }
            return this;
        }

        public Instruction build() {
            return new Instruction(action, values);
        }
    }
}
