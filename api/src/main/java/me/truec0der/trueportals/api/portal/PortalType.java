package me.truec0der.trueportals.api.portal;

public enum PortalType {
    NETHER,
    THE_END,
    REGION;

    public boolean supports(PortalTrigger trigger) {
        return this != REGION || trigger != PortalTrigger.ACTIVATE;
    }

    public static PortalType fromKey(String key) {
        return switch (key) {
            case "NETHER" -> NETHER;
            case "END", "THE_END" -> THE_END;
            case "REGION" -> REGION;
            default -> throw new IllegalArgumentException("Expected type NETHER, END or REGION");
        };
    }
}
