package me.truec0der.trueportals;

import me.truec0der.trueportals.api.instruction.InstructionRegistry;
import me.truec0der.trueportals.api.portal.PortalRegistry;

/**
 * Entry point for plugins that declare {@code depend: [truePortals]}.
 * @param portals portal registry available from {@code onEnable()}
 * @param instructions instruction registry available from {@code onLoad()}
 */
public record TruePortalsAPI(PortalRegistry portals, InstructionRegistry instructions) {
    private static volatile TruePortalsAPI instance;

    /**
     * {@return the active API instance}
     * @throws IllegalStateException if truePortals has not loaded or has been disabled
     */
    public static TruePortalsAPI get() {
        TruePortalsAPI api = instance;
        if (api == null) throw new IllegalStateException("truePortals API is not available");
        return api;
    }

    static void initialize(PortalRegistry portals, InstructionRegistry instructions) {
        if (instance != null) throw new IllegalStateException("truePortals API is already initialized");
        instance = new TruePortalsAPI(portals, instructions);
    }

    static void clear() {
        instance = null;
    }
}
