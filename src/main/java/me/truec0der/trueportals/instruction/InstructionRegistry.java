package me.truec0der.trueportals.instruction;

import me.truec0der.trueportals.instruction.InstructionAction.Bypass;
import me.truec0der.trueportals.instruction.action.CommandAction;
import me.truec0der.trueportals.instruction.action.DestinationAction;
import me.truec0der.trueportals.instruction.action.MessageAction;
import me.truec0der.trueportals.instruction.action.ParticleAction;
import me.truec0der.trueportals.instruction.action.TitleAction;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static me.truec0der.trueportals.instruction.InstructionBehaviour.CANCEL_EVENT;
import static me.truec0der.trueportals.instruction.InstructionBehaviour.STOP_CHAIN;

public final class InstructionRegistry {
    private final Map<String, InstructionAction> actions = new HashMap<>();

    public InstructionRegistry() {
        register(new InstructionAction("cancel-and-stop", Set.of(CANCEL_EVENT, STOP_CHAIN), Bypass.PORTAL));
        register(new InstructionAction("stop-chain", Set.of(STOP_CHAIN), Bypass.NONE));
        register(new InstructionAction("cancel-event", Set.of(CANCEL_EVENT), Bypass.PORTAL));
        register(new CommandAction());
        register(new DestinationAction());
        register(new MessageAction());
        register(new ParticleAction());
        register(new TitleAction());
    }

    public void register(InstructionAction action) {
        if (actions.putIfAbsent(action.getKey(), action) != null) {
            throw new IllegalArgumentException("Duplicate instruction '" + action.getKey() + "'");
        }
    }

    public InstructionAction getAction(String key) {
        return actions.get(key);
    }
}
