package me.truec0der.trueportals.api.instruction;

import org.jetbrains.annotations.Nullable;

/** Built-in and custom instruction actions. Register custom actions in {@code onLoad()} before presets load. */
public interface InstructionRegistry {
    /**
     * Makes an action available to presets and API builders.
     * @param action action to register
     * @throws IllegalArgumentException if its key is already registered
     */
    void register(InstructionAction action);

    /**
     * {@return the registered action, or null if unknown}
     * @param key instruction key
     */
    @Nullable InstructionAction getAction(String key);

    /**
     * {@return a builder for a registered action}
     * @param key instruction key
     * @throws IllegalArgumentException if the key is unknown
     */
    default Instruction.Builder builder(String key) {
        var action = getAction(key);
        if (action == null) throw new IllegalArgumentException("Unknown instruction '" + key + "'");
        return Instruction.builder(action);
    }
}
