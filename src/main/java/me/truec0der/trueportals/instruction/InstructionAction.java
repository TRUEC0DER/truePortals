package me.truec0der.trueportals.instruction;

import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public class InstructionAction {
    private final String key;
    private final List<InstructionArgument> arguments;
    private final Map<String, InstructionArgument> argumentsByKey;
    private final List<InstructionArgument> requiredArguments;
    private final InstructionBehaviour[] behaviours;
    private final BiConsumer<Instruction, Player> handler;

    public InstructionAction(
            String key,
            List<InstructionArgument> arguments,
            List<InstructionBehaviour> behaviours
    ) {
        this(key, arguments, behaviours, (instruction, player) -> {
        });
    }

    public InstructionAction(
            String key,
            List<InstructionArgument> arguments,
            List<InstructionBehaviour> behaviours,
            BiConsumer<Instruction, Player> handler
    ) {
        this.key = key;
        this.arguments = List.copyOf(arguments);
        this.behaviours = behaviours.toArray(InstructionBehaviour[]::new);
        this.handler = handler;

        this.argumentsByKey = this.arguments.stream()
                .collect(Collectors.toUnmodifiableMap(
                        InstructionArgument::getKey,
                        Function.identity()
                ));

        this.requiredArguments = this.arguments.stream()
                .filter(InstructionArgument::isRequired)
                .toList();
    }

    public InstructionArgument getArgument(String key) {
        return argumentsByKey.get(key);
    }

    public boolean hasBehaviour(InstructionBehaviour... behaviours) {
        return Arrays.stream(behaviours)
                .anyMatch(Arrays.asList(this.behaviours)::contains);
    }
}