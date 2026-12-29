package me.truec0der.trueportals.api.portal;

import org.jetbrains.annotations.Nullable;

public interface PortalGroup {
    static PortalGroupDefinition.Builder builder(String id) {
        return new PortalGroupDefinition.Builder(id);
    }

    String id();

    boolean enabled();

    @Nullable String permission();

    @Nullable String bypassPermission();
}
