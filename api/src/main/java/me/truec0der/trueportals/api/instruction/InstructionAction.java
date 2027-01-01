package me.truec0der.trueportals.api.instruction;

import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.api.portal.PortalType;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;

/** Defines an instruction's key, arguments, effects and handler. */
public class InstructionAction {
    private final String key;
    private final Map<String, InstructionArgument<?>> arguments;
    private final List<InstructionArgument<?>> requiredArguments;
    private final Set<InstructionBehaviour> behaviours;
    private final BiConsumer<Instruction, InstructionContext> handler;
    private final BiConsumer<Instruction, PortalType> validator;

    /**
     * {@return a builder for a custom action}
     * @param key unique instruction key without spaces
     */
    public static Builder builder(String key) {
        return new Builder(key);
    }

    /**
     * Creates an action that only affects chain or event processing.
     * @param key unique instruction key without spaces
     * @param behaviours effects applied before execution
     */
    public InstructionAction(String key, Set<InstructionBehaviour> behaviours) {
        this(key, List.of(), behaviours, (instruction, context) -> {});
    }

    /**
     * Creates an action with a handler and no event or chain effects.
     * @param key unique instruction key without spaces
     * @param arguments accepted arguments
     * @param handler callback receiving resolved arguments
     */
    public InstructionAction(String key, List<InstructionArgument<?>> arguments,
                             BiConsumer<Instruction, InstructionContext> handler) {
        this(key, arguments, Set.of(), handler);
    }

    /**
     * Creates an action with explicit event and chain effects.
     * @param key unique instruction key without spaces
     * @param arguments accepted arguments
     * @param behaviours effects applied before execution
     * @param handler callback receiving resolved arguments
     */
    public InstructionAction(String key, List<InstructionArgument<?>> arguments,
                             Set<InstructionBehaviour> behaviours,
                             BiConsumer<Instruction, InstructionContext> handler) {
        this(key, arguments, behaviours, handler, (instruction, type) -> {});
    }

    private InstructionAction(String key, List<InstructionArgument<?>> arguments,
                              Set<InstructionBehaviour> behaviours,
                              BiConsumer<Instruction, InstructionContext> handler,
                              BiConsumer<Instruction, PortalType> validator) {
        if (key.isEmpty() || key.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Expected a non-empty instruction key without spaces");
        }
        this.key = key;
        var byKey = new HashMap<String, InstructionArgument<?>>();
        for (var argument : arguments) {
            if (byKey.putIfAbsent(argument.key(), argument) != null) {
                throw new IllegalArgumentException("Duplicate argument '" + argument.key() + "' in " + key);
            }
        }
        this.arguments = Map.copyOf(byKey);
        this.requiredArguments = arguments.stream().filter(InstructionArgument::required).toList();
        this.behaviours = Set.copyOf(behaviours);
        Objects.requireNonNull(handler);
        this.handler = (instruction, context) -> handler.accept(instruction.forContext(context), context);
        this.validator = Objects.requireNonNull(validator);
    }

    /** {@return the instruction key used in presets and the registry} */
    public String getKey() {
        return key;
    }

    /** {@return argument definitions indexed by name} */
    public Map<String, InstructionArgument<?>> getArguments() {
        return arguments;
    }

    /** {@return required arguments in declaration order} */
    public List<InstructionArgument<?>> getRequiredArguments() {
        return requiredArguments;
    }

    /** {@return effects applied when preparing the chain} */
    public Set<InstructionBehaviour> getBehaviours() {
        return behaviours;
    }

    /**
     * Checked before applying behaviours or resolving arguments.
     * @param context portal event being processed
     * @return whether to include this action in the instruction chain
     */
    public boolean appliesTo(InstructionContext context) {
        return true;
    }

    /** {@return the callback that resolves dynamic arguments and runs this action} */
    public BiConsumer<Instruction, InstructionContext> getHandler() {
        return handler;
    }

    /**
     * {@return the argument definition, or null if unknown}
     * @param key argument name
     */
    public InstructionArgument<?> getArgument(String key) {
        return arguments.get(key);
    }

    /**
     * Checks a preset before registration. By default, dynamic values are validated at execution.
     * @param instruction instruction that may contain placeholders
     * @param type target portal type
     */
    public void validateTemplate(Instruction instruction, PortalType type) {
        if (!instruction.isDynamic()) validate(instruction, type);
    }

    /**
     * Checks resolved values. Throw {@link IllegalArgumentException} to reject them.
     * @param instruction instruction with typed values
     * @param type target portal type
     */
    public void validate(Instruction instruction, PortalType type) {
        validator.accept(instruction, type);
    }

    /**
     * {@return whether the action applies the given effect}
     * @param behaviour effect to check
     */
    public boolean hasBehaviour(InstructionBehaviour behaviour) {
        return behaviours.contains(behaviour);
    }

    /** Builds a custom action for the instruction registry. */
    public static final class Builder {
        private final String key;
        private final List<InstructionArgument<?>> arguments = new ArrayList<>();
        private final Set<InstructionBehaviour> behaviours = EnumSet.noneOf(InstructionBehaviour.class);
        private BiConsumer<Instruction, InstructionContext> handler = (instruction, context) -> {};
        private BiConsumer<Instruction, PortalType> validator = (instruction, type) -> {};

        private Builder(String key) {
            this.key = key;
        }

        /**
         * Adds argument definitions.
         * @param arguments required or optional arguments with distinct keys
         * @return this builder
         */
        public Builder arguments(InstructionArgument<?>... arguments) {
            this.arguments.addAll(List.of(arguments));
            return this;
        }

        /**
         * Adds effects that apply before handlers run.
         * @param behaviours effects on the event or chain
         * @return this builder
         */
        public Builder behaviours(InstructionBehaviour... behaviours) {
            this.behaviours.addAll(List.of(behaviours));
            return this;
        }

        /**
         * Sets the callback to run after argument resolution.
         * @param handler code to execute for this action
         * @return this builder
         */
        public Builder handler(BiConsumer<Instruction, InstructionContext> handler) {
            this.handler = handler;
            return this;
        }

        /**
         * Checks typed arguments against the target portal type.
         * @param validator callback that throws {@link IllegalArgumentException} for invalid values
         * @return this builder
         */
        public Builder validator(BiConsumer<Instruction, PortalType> validator) {
            this.validator = validator;
            return this;
        }

        /**
         * {@return the action ready for registration}
         * @throws IllegalArgumentException for an invalid action key or duplicate argument names
         */
        public InstructionAction build() {
            return new InstructionAction(key, arguments, behaviours, handler, validator);
        }
    }
}
