package me.truec0der.trueportals.instruction;

import java.util.ArrayList;
import java.util.List;

public class InstructionRegistry {
    private List<InstructionAction> actions = new ArrayList<>();

    public InstructionRegistry() {
        init();
    }

    public List<InstructionAction> getActions() {
        return new ArrayList<>(actions);
    }

    public InstructionAction getAction(String key) {
        return getActions().stream().filter(action -> action.getKey().equals(key)).findFirst().orElse(null);
    }

    public void init() {
        actions.add(
                new InstructionAction(
                        "cancel",
                        List.of(),
                        List.of(
                                InstructionBehaviour.CANCEL_EVENT,
                                InstructionBehaviour.STOP_CHAIN
                        )
                )
        );

        actions.add(
                new InstructionAction(
                        "destination",
                        List.of(
                                new InstructionArgument("x", InstructionArgumentType.DOUBLE),
                                new InstructionArgument("y", InstructionArgumentType.DOUBLE),
                                new InstructionArgument("z", InstructionArgumentType.DOUBLE),
                                InstructionArgument.optional("yaw", InstructionArgumentType.FLOAT),
                                InstructionArgument.optional("pitch", InstructionArgumentType.FLOAT)
                        ),
                        List.of(InstructionBehaviour.CANCEL_EVENT)
                )
        );

        actions.add(
                new InstructionAction(
                        "message",
                        List.of(
                                new InstructionArgument("text", InstructionArgumentType.STRING)
                        ),
                        List.of(InstructionBehaviour.NONE),
                        (instruction, player) -> {
                            String text = instruction.get("text", String.class);
                            player.sendMessage(text);
                        }
                )
        );
    }
}
