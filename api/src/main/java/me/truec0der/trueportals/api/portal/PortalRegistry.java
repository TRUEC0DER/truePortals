package me.truec0der.trueportals.api.portal;

import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Manages file presets and plugin-owned portals. Use on the server thread from {@code onEnable()} onwards.
 * Group selectors accept an ID or a one-based position such as {@code #1}.
 */
public interface PortalRegistry {
    /**
     * Registers an in-memory portal that survives preset reloads until its owner is disabled.
     * @param owner enabled plugin responsible for the portal
     * @param portal region and actions to register
     * @throws IllegalArgumentException if the ID is taken or the definition is invalid
     */
    void register(Plugin owner, PortalDefinition portal);

    /**
     * Removes a portal only if the given plugin owns it.
     * @param owner registering plugin
     * @param id portal ID
     * @return true if the portal was removed
     */
    boolean unregister(Plugin owner, String id);

    /**
     * Removes all portals registered by the given plugin.
     * @param owner registering plugin
     */
    void unregisterAll(Plugin owner);

    /**
     * {@return a snapshot of the portal, or null if unknown}
     * @param id portal ID
     */
    @Nullable Portal getPortal(String id);

    /** {@return snapshots of all registered portals and file presets} */
    List<Portal> getPortals();

    /**
     * {@return snapshots of portals of the given type}
     * @param type portal type to include
     */
    List<Portal> getPortals(PortalType type);

    /**
     * {@return all region portals containing the given block}
     * @param location position to check
     */
    List<Portal> getPortals(Location location);

    /**
     * Updates a group immediately. File presets also save the change to disk.
     * @param portal portal ID
     * @param trigger event containing the group
     * @param group group ID or position
     * @param enabled new group state
     */
    void setGroupEnabled(String portal, PortalTrigger trigger, String group, boolean enabled);

    /**
     * Switches a group between enabled and disabled.
     * @param portal portal ID
     * @param trigger event containing the group
     * @param group group ID or position
     * @return the new enabled state
     */
    boolean toggleGroup(String portal, PortalTrigger trigger, String group);
}
