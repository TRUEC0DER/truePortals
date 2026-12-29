package me.truec0der.trueportals.api.portal;

import me.truec0der.trueportals.api.instruction.InstructionContext;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Immutable region portal ready for {@link PortalRegistry#register}.
 * @param id unique portal ID
 * @param region blocks tracked for entry
 * @param tickInterval server ticks between runs, or zero to disable ticking
 * @param groups ordered groups for each trigger
 */
public record PortalDefinition(String id, PortalRegion region, int tickInterval,
                               Map<PortalTrigger, List<PortalGroupDefinition>> groups) {
    /** Checks the portal settings and copies the group lists. */
    public PortalDefinition {
        if (id.isEmpty() || id.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Expected a non-empty portal ID without spaces");
        }
        Objects.requireNonNull(region, "Missing portal region");
        if (tickInterval < 0) throw new IllegalArgumentException("Tick interval must be 0 or greater");
        var copy = new EnumMap<PortalTrigger, List<PortalGroupDefinition>>(PortalTrigger.class);
        groups.forEach((trigger, entries) -> {
            if (!PortalType.REGION.supports(trigger)) {
                throw new IllegalArgumentException("REGION does not support " + trigger.key());
            }
            copy.put(trigger, List.copyOf(entries));
        });
        groups = Map.copyOf(copy);
    }

    /** Builds a region portal with groups in the order they are added. */
    public static final class Builder {
        private final String id;
        private final Map<PortalTrigger, List<PortalGroupDefinition>> groups = new EnumMap<>(PortalTrigger.class);
        private PortalRegion region;
        private int tickInterval = 20;

        Builder(String id) {
            this.id = id;
        }

        /**
         * Sets the required entry region.
         * @param region block bounds to track
         * @return this builder
         */
        public Builder region(PortalRegion region) {
            this.region = region;
            return this;
        }

        /**
         * Sets the timer interval. The default is 20 ticks.
         * @param interval server ticks between runs, or zero to disable ticking
         * @return this builder
         */
        public Builder tickInterval(int interval) {
            this.tickInterval = interval;
            return this;
        }

        /**
         * Appends an existing group.
         * @param trigger entry or timer event
         * @param group group to append
         * @return this builder
         */
        public Builder group(PortalTrigger trigger, PortalGroupDefinition group) {
            groups.computeIfAbsent(trigger, key -> new ArrayList<>()).add(group);
            return this;
        }

        /**
         * Appends a group of instruction lines.
         * @param trigger entry or timer event
         * @param id group ID
         * @param lines instructions in preset syntax
         * @return this builder
         */
        public Builder group(PortalTrigger trigger, String id, String... lines) {
            return group(trigger, PortalGroup.builder(id).run(lines).build());
        }

        /**
         * Appends a group with one callback.
         * @param trigger entry or timer event
         * @param id group ID
         * @param handler callback to run
         * @return this builder
         */
        public Builder group(PortalTrigger trigger, String id, Consumer<InstructionContext> handler) {
            return group(trigger, PortalGroup.builder(id).run(handler).build());
        }

        /**
         * Adds an unnamed group that runs once per entry.
         * @param handler callback for the entering player
         * @return this builder
         */
        public Builder onEnter(Consumer<InstructionContext> handler) {
            return group(PortalTrigger.ENTER, "", handler);
        }

        /**
         * Adds a named entry group.
         * @param id group ID
         * @param configure group settings and steps
         * @return this builder
         */
        public Builder onEnter(String id, Consumer<PortalGroupDefinition.Builder> configure) {
            return configureGroup(PortalTrigger.ENTER, id, configure);
        }

        /**
         * Adds an unnamed timer group.
         * @param handler callback that runs without a player
         * @return this builder
         */
        public Builder onTick(Consumer<InstructionContext> handler) {
            return group(PortalTrigger.TICK, "", handler);
        }

        /**
         * Adds a named timer group.
         * @param id group ID
         * @param configure group settings and steps
         * @return this builder
         */
        public Builder onTick(String id, Consumer<PortalGroupDefinition.Builder> configure) {
            return configureGroup(PortalTrigger.TICK, id, configure);
        }

        private Builder configureGroup(PortalTrigger trigger, String id, Consumer<PortalGroupDefinition.Builder> configure) {
            var group = PortalGroup.builder(id);
            configure.accept(group);
            return group(trigger, group.build());
        }

        /** {@return a portal definition for registration} */
        public PortalDefinition build() {
            return new PortalDefinition(id, region, tickInterval, groups);
        }
    }
}
