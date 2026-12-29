package me.truec0der.trueportals.api.portal;

import me.truec0der.trueportals.api.instruction.InstructionContext;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public record PortalDefinition(String id, PortalRegion region, int tickInterval,
                               Map<PortalTrigger, List<PortalGroupDefinition>> groups) {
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

    public static final class Builder {
        private final String id;
        private final Map<PortalTrigger, List<PortalGroupDefinition>> groups = new EnumMap<>(PortalTrigger.class);
        private PortalRegion region;
        private int tickInterval = 20;

        Builder(String id) {
            this.id = id;
        }

        public Builder region(PortalRegion region) {
            this.region = region;
            return this;
        }

        public Builder tickInterval(int interval) {
            this.tickInterval = interval;
            return this;
        }

        public Builder group(PortalTrigger trigger, PortalGroupDefinition group) {
            groups.computeIfAbsent(trigger, key -> new ArrayList<>()).add(group);
            return this;
        }

        public Builder group(PortalTrigger trigger, String id, String... lines) {
            return group(trigger, PortalGroup.builder(id).run(lines).build());
        }

        public Builder group(PortalTrigger trigger, String id, Consumer<InstructionContext> handler) {
            return group(trigger, PortalGroup.builder(id).run(handler).build());
        }

        public Builder onEnter(Consumer<InstructionContext> handler) {
            return group(PortalTrigger.ENTER, "", handler);
        }

        public Builder onEnter(String id, Consumer<PortalGroupDefinition.Builder> configure) {
            return configureGroup(PortalTrigger.ENTER, id, configure);
        }

        public Builder onTick(Consumer<InstructionContext> handler) {
            return group(PortalTrigger.TICK, "", handler);
        }

        public Builder onTick(String id, Consumer<PortalGroupDefinition.Builder> configure) {
            return configureGroup(PortalTrigger.TICK, id, configure);
        }

        private Builder configureGroup(PortalTrigger trigger, String id, Consumer<PortalGroupDefinition.Builder> configure) {
            var group = PortalGroup.builder(id);
            configure.accept(group);
            return group(trigger, group.build());
        }

        public PortalDefinition build() {
            return new PortalDefinition(id, region, tickInterval, groups);
        }
    }
}
