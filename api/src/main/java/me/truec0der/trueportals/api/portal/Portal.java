package me.truec0der.trueportals.api.portal;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface Portal {
    static PortalDefinition.Builder builder(String id) {
        return new PortalDefinition.Builder(id);
    }

    String id();

    PortalType type();

    @Nullable PortalRegion region();

    int tickInterval();

    List<? extends PortalGroup> groups(PortalTrigger trigger);
}
