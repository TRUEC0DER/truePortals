package me.truec0der.trueportals.api.portal;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Read-only portal snapshot. Query the registry again after a reload or group change. */
public interface Portal {
    /**
     * {@return a builder for a region portal}
     * @param id unique portal ID without spaces
     */
    static PortalDefinition.Builder builder(String id) {
        return new PortalDefinition.Builder(id);
    }

    /** {@return the portal ID, derived from the file name for YAML presets} */
    String id();

    /** {@return the kind of portal this preset controls} */
    PortalType type();

    /** {@return the tracked region, or null for a vanilla portal} */
    @Nullable PortalRegion region();

    /** {@return the interval in server ticks, or zero when ticking is disabled} */
    int tickInterval();

    /**
     * {@return all groups in execution order, including disabled groups}
     * @param trigger event to inspect
     */
    List<? extends PortalGroup> groups(PortalTrigger trigger);
}
