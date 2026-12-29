package me.truec0der.trueportals.api.portal;

/** Events that start a portal's instruction chain. */
public enum PortalTrigger {
    /** An attempt to activate a vanilla portal. */
    ACTIVATE("on-activate"),
    /** Portal entry, including teleportation into a region. */
    ENTER("on-enter"),
    /** A scheduled run for the portal, without a player. */
    TICK("on-tick");

    private final String key;

    PortalTrigger(String key) {
        this.key = key;
    }

    /** {@return the trigger name used in YAML} */
    public String key() {
        return key;
    }

    /**
     * {@return the matching trigger, or null for an unknown key}
     * @param key exact YAML name, such as {@code on-enter}
     */
    public static PortalTrigger fromKey(String key) {
        for (PortalTrigger trigger : values()) {
            if (trigger.key.equals(key)) return trigger;
        }
        return null;
    }
}
