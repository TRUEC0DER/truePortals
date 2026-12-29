package me.truec0der.trueportals.api.portal;

import org.jetbrains.annotations.Nullable;

/** Read-only settings for a group of ordered instructions. */
public interface PortalGroup {
    /**
     * {@return a builder for an enabled group}
     * @param id group ID, or an empty string for an unnamed group
     */
    static PortalGroupDefinition.Builder builder(String id) {
        return new PortalGroupDefinition.Builder(id);
    }

    /** {@return the group ID, or an empty string for an unnamed group} */
    String id();

    /** {@return whether the group is enabled before permission checks} */
    boolean enabled();

    /** {@return the permission required to run the group, or null for no requirement} */
    @Nullable String permission();

    /** {@return the permission that skips the entire group, or null for no bypass} */
    @Nullable String bypassPermission();
}
