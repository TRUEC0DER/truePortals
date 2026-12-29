package me.truec0der.trueportals.api.portal;

/** Kinds of portals supported by truePortals. */
public enum PortalType {
    /** Vanilla Nether portals. */
    NETHER,
    /** Vanilla End portals. */
    THE_END,
    /** A custom region defined by two block positions. */
    REGION;

    /**
     * {@return whether this type supports the trigger}
     * @param trigger event to check
     */
    public boolean supports(PortalTrigger trigger) {
        return this != REGION || trigger != PortalTrigger.ACTIVATE;
    }

    /**
     * {@return the type for a case-sensitive preset key}
     * @param key {@code NETHER}, {@code END}, {@code THE_END} or {@code REGION}
     * @throws IllegalArgumentException for an unknown key
     */
    public static PortalType fromKey(String key) {
        return switch (key) {
            case "NETHER" -> NETHER;
            case "END", "THE_END" -> THE_END;
            case "REGION" -> REGION;
            default -> throw new IllegalArgumentException("Expected type NETHER, END or REGION");
        };
    }
}
