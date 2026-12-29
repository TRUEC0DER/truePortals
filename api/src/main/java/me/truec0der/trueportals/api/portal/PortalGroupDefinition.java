package me.truec0der.trueportals.api.portal;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * An ordered group of instructions and callbacks. Timer groups cannot use permissions.
 * @param id group ID, empty for an unnamed group
 * @param enabled initial group state
 * @param permission required permission, or null
 * @param bypassPermission permission that skips the group, or null
 * @param steps actions in execution order
 */
public record PortalGroupDefinition(String id, boolean enabled, @Nullable String permission,
                                    @Nullable String bypassPermission, List<Step> steps) implements PortalGroup {
    /** Copies the steps so later builder changes cannot affect this group. */
    public PortalGroupDefinition {
        Objects.requireNonNull(id, "Missing group ID");
        steps = List.copyOf(steps);
    }

    /** One entry in a group's execution sequence. */
    public sealed interface Step permits Line, Handler, Prepared {}

    /**
     * An instruction built through the API.
     * @param instruction reusable instruction with its arguments
     */
    public record Prepared(Instruction instruction) implements Step {
        /** Requires a non-null instruction. */
        public Prepared {
            Objects.requireNonNull(instruction, "Missing instruction");
        }
    }

    /**
     * An instruction parsed when the portal is registered.
     * @param text one line in preset syntax
     */
    public record Line(String text) implements Step {
        /** Requires a non-null instruction line. */
        public Line {
            Objects.requireNonNull(text, "Missing instruction");
        }
    }

    /**
     * A callback that runs alongside instructions.
     * @param action code to run with the current context
     */
    public record Handler(Consumer<InstructionContext> action) implements Step {
        /** Requires a non-null callback. */
        public Handler {
            Objects.requireNonNull(action, "Missing handler");
        }
    }

    /** Builds a group by appending steps in execution order. */
    public static final class Builder {
        private final String id;
        private final List<Step> steps = new ArrayList<>();
        private boolean enabled = true;
        private String permission;
        private String bypassPermission;

        Builder(String id) {
            this.id = id;
        }

        /**
         * Sets the initial state. Groups start enabled.
         * @param enabled whether the group may run
         * @return this builder
         */
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        /**
         * Restricts the group to players with a permission.
         * @param permission required permission, or null to clear it
         * @return this builder
         */
        public Builder permission(String permission) {
            this.permission = permission;
            return this;
        }

        /**
         * Skips the entire group even if the player meets its other requirements.
         * @param permission bypass permission, or null to clear it
         * @return this builder
         */
        public Builder bypassPermission(String permission) {
            this.bypassPermission = permission;
            return this;
        }

        /**
         * Appends one or more instruction lines.
         * @param lines instructions in preset syntax
         * @return this builder
         */
        public Builder run(String... lines) {
            for (String line : lines) steps.add(new Line(line));
            return this;
        }

        /**
         * Appends a prepared instruction.
         * @param instruction instruction whose placeholders resolve at execution
         * @return this builder
         */
        public Builder run(Instruction instruction) {
            steps.add(new Prepared(instruction));
            return this;
        }

        /**
         * Appends a callback at this point in the chain.
         * @param handler code to run with the current context
         * @return this builder
         */
        public Builder run(Consumer<InstructionContext> handler) {
            steps.add(new Handler(handler));
            return this;
        }

        /** {@return a snapshot of the configured group} */
        public PortalGroupDefinition build() {
            return new PortalGroupDefinition(id, enabled, permission, bypassPermission, steps);
        }
    }
}
