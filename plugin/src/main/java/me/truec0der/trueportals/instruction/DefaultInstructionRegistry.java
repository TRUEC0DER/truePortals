package me.truec0der.trueportals.instruction;

import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionRegistry;
import me.truec0der.trueportals.instruction.action.CommandAction;
import me.truec0der.trueportals.instruction.action.DelayAction;
import me.truec0der.trueportals.instruction.action.DestinationAction;
import me.truec0der.trueportals.instruction.action.MessageAction;
import me.truec0der.trueportals.instruction.action.ParticleAction;
import me.truec0der.trueportals.instruction.action.SendServerAction;
import me.truec0der.trueportals.instruction.action.TitleAction;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.Map;

import static me.truec0der.trueportals.api.instruction.InstructionBehaviour.CANCEL_EVENT;
import static me.truec0der.trueportals.api.instruction.InstructionBehaviour.STOP_CHAIN;

public final class DefaultInstructionRegistry implements InstructionRegistry {
    private final Map<String, InstructionAction> actions = new HashMap<>();

    public DefaultInstructionRegistry(Plugin plugin) {
        register(InstructionAction.builder("cancel-and-stop").behaviours(CANCEL_EVENT, STOP_CHAIN).build());
        register(InstructionAction.builder("stop-chain").behaviours(STOP_CHAIN).build());
        register(InstructionAction.builder("cancel-event").behaviours(CANCEL_EVENT).build());
        register(new CommandAction());
        register(new DelayAction());
        register(new DestinationAction());
        register(new MessageAction());
        register(new ParticleAction());
        register(new SendServerAction(plugin));
        register(new TitleAction());
    }

    @Override
    public void register(InstructionAction action) {
        if (actions.putIfAbsent(action.getKey(), action) != null) {
            throw new IllegalArgumentException("Duplicate instruction '" + action.getKey() + "'");
        }
    }

    @Override
    public InstructionAction getAction(String key) {
        return actions.get(key);
    }
}
