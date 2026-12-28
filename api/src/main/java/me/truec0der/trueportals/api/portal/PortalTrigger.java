package me.truec0der.trueportals.api.portal;

public enum PortalTrigger {
    ACTIVATE("on-activate"),
    ENTER("on-enter"),
    TICK("on-tick");

    private final String key;

    PortalTrigger(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    public static PortalTrigger fromKey(String key) {
        for (PortalTrigger trigger : values()) {
            if (trigger.key.equals(key)) return trigger;
        }
        return null;
    }
}
