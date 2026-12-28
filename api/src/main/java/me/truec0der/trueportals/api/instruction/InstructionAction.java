package me.truec0der.trueportals.api.instruction;

import lombok.Getter;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.api.portal.PortalType;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public class InstructionAction {
    public enum Bypass {
        NONE, PORTAL, DESTINATION
    }

    private final String key;
    private final Map<String, InstructionArgument<?>> arguments;
    private final List<InstructionArgument<?>> requiredArguments;
    private final Set<InstructionBehaviour> behaviours;
    private final Bypass bypass;
    private final BiConsumer<Instruction, InstructionContext> handler;

    public InstructionAction(String key, Set<InstructionBehaviour> behaviours, Bypass bypass) {
        this(key, List.of(), behaviours, bypass, (instruction, context) -> {});
    }

    public InstructionAction(String key, List<InstructionArgument<?>> arguments,
                             BiConsumer<Instruction, InstructionContext> handler) {
        this(key, arguments, Set.of(), Bypass.NONE, handler);
    }

    public InstructionAction(String key, List<InstructionArgument<?>> arguments,
                             Set<InstructionBehaviour> behaviours, Bypass bypass,
                             BiConsumer<Instruction, InstructionContext> handler) {
        this.key = key;
        this.arguments = arguments.stream()
                .collect(Collectors.toUnmodifiableMap(InstructionArgument::key, Function.identity()));
        this.requiredArguments = arguments.stream().filter(InstructionArgument::required).toList();
        this.behaviours = Set.copyOf(behaviours);
        this.bypass = bypass;
        this.handler = handler;
    }

    public InstructionArgument<?> getArgument(String key) {
        return arguments.get(key);
    }

    public void validate(Instruction instruction, PortalType type) {}

    public boolean hasBehaviour(InstructionBehaviour behaviour) {
        return behaviours.contains(behaviour);
    }
}
