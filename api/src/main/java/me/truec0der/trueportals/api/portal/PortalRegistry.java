package me.truec0der.trueportals.api.portal;

import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface PortalRegistry {
    @Nullable Portal getPortal(String id);

    List<Portal> getPortals();

    List<Portal> getPortals(PortalType type);

    List<Portal> getPortals(Location location);

    void setGroupEnabled(String portal, PortalTrigger trigger, String group, boolean enabled);

    boolean toggleGroup(String portal, PortalTrigger trigger, String group);
}
