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

public class InstructionAction {
    private final String key;
    private final Map<String, InstructionArgument<?>> arguments;
    private final List<InstructionArgument<?>> requiredArguments;
    private final Set<InstructionBehaviour> behaviours;
    private final BiConsumer<Instruction, InstructionContext> handler;
    private final BiConsumer<Instruction, PortalType> validator;

    public static Builder builder(String key) {
        return new Builder(key);
    }

    public InstructionAction(String key, Set<InstructionBehaviour> behaviours) {
        this(key, List.of(), behaviours, (instruction, context) -> {});
    }

    public InstructionAction(String key, List<InstructionArgument<?>> arguments,
                             BiConsumer<Instruction, InstructionContext> handler) {
        this(key, arguments, Set.of(), handler);
    }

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

    public String getKey() {
        return key;
    }

    public Map<String, InstructionArgument<?>> getArguments() {
        return arguments;
    }

    public List<InstructionArgument<?>> getRequiredArguments() {
        return requiredArguments;
    }

    public Set<InstructionBehaviour> getBehaviours() {
        return behaviours;
    }

    public BiConsumer<Instruction, InstructionContext> getHandler() {
        return handler;
    }

    public InstructionArgument<?> getArgument(String key) {
        return arguments.get(key);
    }

    public void validateTemplate(Instruction instruction, PortalType type) {
        if (!instruction.isDynamic()) validate(instruction, type);
    }

    public void validate(Instruction instruction, PortalType type) {
        validator.accept(instruction, type);
    }

    public boolean hasBehaviour(InstructionBehaviour behaviour) {
        return behaviours.contains(behaviour);
    }

    public static final class Builder {
        private final String key;
        private final List<InstructionArgument<?>> arguments = new ArrayList<>();
        private final Set<InstructionBehaviour> behaviours = EnumSet.noneOf(InstructionBehaviour.class);
        private BiConsumer<Instruction, InstructionContext> handler = (instruction, context) -> {};
        private BiConsumer<Instruction, PortalType> validator = (instruction, type) -> {};

        private Builder(String key) {
            this.key = key;
        }

        public Builder arguments(InstructionArgument<?>... arguments) {
            this.arguments.addAll(List.of(arguments));
            return this;
        }

        public Builder behaviours(InstructionBehaviour... behaviours) {
            this.behaviours.addAll(List.of(behaviours));
            return this;
        }

        public Builder handler(BiConsumer<Instruction, InstructionContext> handler) {
            this.handler = handler;
            return this;
        }

        public Builder validator(BiConsumer<Instruction, PortalType> validator) {
            this.validator = validator;
            return this;
        }

        public InstructionAction build() {
            return new InstructionAction(key, arguments, behaviours, handler, validator);
        }
    }
}
