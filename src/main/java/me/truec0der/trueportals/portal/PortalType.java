package me.truec0der.trueportals.portal;

public enum PortalType {
    NETHER,
    THE_END;

    public static PortalType fromKey(String key) {
        return switch (key) {
            case "NETHER" -> NETHER;
            case "END", "THE_END" -> THE_END;
            default -> throw new IllegalArgumentException("Expected type NETHER or END");
        };
    }
}
