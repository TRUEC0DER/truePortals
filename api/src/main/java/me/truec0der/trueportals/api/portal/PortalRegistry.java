package me.truec0der.trueportals.api.portal;

import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface PortalRegistry {
    void register(Plugin owner, PortalDefinition portal);

    boolean unregister(Plugin owner, String id);

    void unregisterAll(Plugin owner);

    @Nullable Portal getPortal(String id);

    List<Portal> getPortals();

    List<Portal> getPortals(PortalType type);

    List<Portal> getPortals(Location location);

    void setGroupEnabled(String portal, PortalTrigger trigger, String group, boolean enabled);

    boolean toggleGroup(String portal, PortalTrigger trigger, String group);
}
