package me.truec0der.trueportals.api.portal;

import org.jetbrains.annotations.Nullable;

public interface PortalGroup {
    String id();

    boolean enabled();

    @Nullable String permission();
}
