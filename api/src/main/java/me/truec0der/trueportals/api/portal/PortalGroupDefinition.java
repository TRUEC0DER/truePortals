package me.truec0der.trueportals.api.portal;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public record PortalGroupDefinition(String id, boolean enabled, @Nullable String permission,
                                    @Nullable String bypassPermission, List<Step> steps) implements PortalGroup {
    public PortalGroupDefinition {
        Objects.requireNonNull(id, "Missing group ID");
        steps = List.copyOf(steps);
    }

    public sealed interface Step permits Line, Handler, Prepared {}

    public record Prepared(Instruction instruction) implements Step {
        public Prepared {
            Objects.requireNonNull(instruction, "Missing instruction");
        }
    }

    public record Line(String text) implements Step {
        public Line {
            Objects.requireNonNull(text, "Missing instruction");
        }
    }

    public record Handler(Consumer<InstructionContext> action) implements Step {
        public Handler {
            Objects.requireNonNull(action, "Missing handler");
        }
    }

    public static final class Builder {
        private final String id;
        private final List<Step> steps = new ArrayList<>();
        private boolean enabled = true;
        private String permission;
        private String bypassPermission;

        Builder(String id) {
            this.id = id;
        }

        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder permission(String permission) {
            this.permission = permission;
            return this;
        }

        public Builder bypassPermission(String permission) {
            this.bypassPermission = permission;
            return this;
        }

        public Builder run(String... lines) {
            for (String line : lines) steps.add(new Line(line));
            return this;
        }

        public Builder run(Instruction instruction) {
            steps.add(new Prepared(instruction));
            return this;
        }

        public Builder run(Consumer<InstructionContext> handler) {
            steps.add(new Handler(handler));
            return this;
        }

        public PortalGroupDefinition build() {
            return new PortalGroupDefinition(id, enabled, permission, bypassPermission, steps);
        }
    }
}
