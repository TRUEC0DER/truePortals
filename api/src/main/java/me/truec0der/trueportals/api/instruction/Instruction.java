package me.truec0der.trueportals.api.instruction;

import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** An action with argument values. Each handler receives values resolved for its own context. */
public final class Instruction {
    private final InstructionAction action;
    private final Map<String, Object> parsedArguments;
    private final Map<String, String> templates;

    /**
     * {@return a builder for a single instruction}
     * @param action action to invoke
     */
    public static Builder builder(InstructionAction action) {
        return new Builder(action);
    }

    /**
     * Checks the supplied arguments and retains templates for execution.
     * @param action action to invoke
     * @param parsedArguments typed values or placeholder templates, keyed by argument name
     * @throws IllegalArgumentException for unknown, missing required or mistyped arguments
     */
    public Instruction(InstructionAction action, Map<String, Object> parsedArguments) {
        this.action = action;
        var values = new HashMap<>(parsedArguments);
        var templates = new HashMap<String, String>();
        for (var entry : parsedArguments.entrySet()) {
            var argument = action.getArgument(entry.getKey());
            if (argument == null) throw new IllegalArgumentException("Unknown argument '" + entry.getKey() + "'");
            if (entry.getValue() instanceof String text && argument.hasPlaceholders(text)) {
                templates.put(argument.key(), text);
                if (argument.type() != String.class) values.remove(argument.key());
                continue;
            }
            if (!argument.type().isInstance(entry.getValue())) {
                throw new IllegalArgumentException("Expected " + argument.type().getSimpleName() + " for '" + argument.key() + "'");
            }
        }
        this.parsedArguments = Map.copyOf(values);
        this.templates = Map.copyOf(templates);
        for (var argument : action.getRequiredArguments()) {
            if (!hasArgument(argument)) {
                throw new IllegalArgumentException("Missing required argument '" + argument.key() + "'");
            }
        }
    }

    private Instruction(Instruction source, InstructionContext context) {
        this.action = source.action;
        this.templates = Map.of();
        var values = new HashMap<>(source.parsedArguments);
        source.templates.forEach((key, template) -> {
            var argument = action.getArgument(key);
            try {
                String value = context.resolvePlaceholders(template);
                Object parsed = argument.parse(value);
                if (!argument.type().isInstance(parsed)) throw new IllegalArgumentException("Unexpected parser result");
                values.put(key, parsed);
            } catch (RuntimeException e) {
                throw new ResolutionException("Invalid " + argument.type().getSimpleName() + " for '" + key + "' (" + template + ")", e);
            }
        });
        this.parsedArguments = Map.copyOf(values);
    }

    Instruction forContext(InstructionContext context) {
        if (!isDynamic()) return this;
        var resolved = new Instruction(this, context);
        try {
            action.validate(resolved, context.portal().type());
        } catch (RuntimeException e) {
            throw new ResolutionException("Invalid arguments", e);
        }
        return resolved;
    }

    /** {@return the action that defines this instruction's arguments and handler} */
    public InstructionAction getAction() {
        return action;
    }

    /** {@return whether any arguments still need placeholder substitution} */
    public boolean isDynamic() {
        return !templates.isEmpty();
    }

    /**
     * {@return whether a value was supplied, including an unresolved template}
     * @param argument argument to check
     */
    public boolean hasArgument(InstructionArgument<?> argument) {
        return parsedArguments.containsKey(argument.key()) || templates.containsKey(argument.key());
    }

    /** A placeholder failed to resolve, parse or validate. The chain skips this instruction. */
    public static final class ResolutionException extends IllegalArgumentException {
        private ResolutionException(String message, RuntimeException cause) {
            super(message + ": " + cause.getMessage(), cause);
        }
    }

    /**
     * {@return the typed value, or null if absent or awaiting conversion}
     * @param <T> argument type
     * @param argument argument declared by the action
     */
    public <T> T get(InstructionArgument<T> argument) {
        return argument.type().cast(parsedArguments.get(argument.key()));
    }

    /**
     * {@return the typed value if available}
     * @param <T> argument type
     * @param argument argument declared by the action
     */
    public <T> Optional<T> getOptional(InstructionArgument<T> argument) {
        return Optional.ofNullable(get(argument));
    }

    /** Collects values for a single action. Each argument can be set once. */
    public static final class Builder {
        private final InstructionAction action;
        private final Map<String, Object> values = new HashMap<>();

        private Builder(InstructionAction action) {
            this.action = Objects.requireNonNull(action);
        }

        /**
         * Sets a typed value.
         * @param <T> argument type
         * @param argument argument declared by the action
         * @param value value of the declared type
         * @return this builder
         */
        public <T> Builder argument(InstructionArgument<T> argument, T value) {
            if (!argument.equals(action.getArgument(argument.key()))) {
                throw new IllegalArgumentException("Argument '" + argument.key() + "' does not belong to " + action.getKey());
            }
            return put(argument.key(), value);
        }

        /**
         * Parses a literal now or defers a template until execution.
         * @param key argument name
         * @param value text such as {@code 100} or {@code %player_x%}
         * @return this builder
         */
        public Builder argument(String key, String value) {
            var argument = action.getArgument(key);
            if (argument == null) throw new IllegalArgumentException("Unknown argument '" + key + "'");
            return put(key, argument.hasPlaceholders(value) ? value : argument.parse(value));
        }

        private Builder put(String key, Object value) {
            if (values.putIfAbsent(key, Objects.requireNonNull(value)) != null) {
                throw new IllegalArgumentException("Duplicate argument '" + key + "'");
            }
            return this;
        }

        /**
         * {@return the prepared instruction}
         * @throws IllegalArgumentException if a required argument is missing
         */
        public Instruction build() {
            return new Instruction(action, values);
        }
    }
}
