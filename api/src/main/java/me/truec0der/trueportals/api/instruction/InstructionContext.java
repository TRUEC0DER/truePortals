package me.truec0der.trueportals.api.instruction;

import me.truec0der.trueportals.api.portal.Portal;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletionStage;

/** Portal and entity information for a single execution. */
public interface InstructionContext {
    /** {@return the triggering entity, or null when no entity is involved} */
    @Nullable Entity entity();

    /** {@return the portal running this instruction} */
    Portal portal();

    /** {@return the event that started this chain} */
    PortalTrigger trigger();

    /** {@return the triggering player, or null for timers and other entities} */
    default @Nullable Player getPlayer() {
        return entity() instanceof Player player ? player : null;
    }

    /**
     * Expands text created inside a handler. Instruction arguments already resolve by default.
     * @param text text containing placeholders such as {@code %portal_id%}
     * @return text with available values substituted
     */
    String resolvePlaceholders(String text);

    /**
     * Pauses the remaining chain after this handler returns. Call only inside a handler.
     * @param ticks non-negative server ticks, zero continues immediately
     */
    default void delay(int ticks) {
        throw new IllegalStateException("No running instruction");
    }

    /**
     * Resumes on the server thread after successful completion. Failure stops this chain.
     * Call inside the handler, not from a completion callback. The caller owns the operation.
     * @param stage asynchronous operation to wait for
     */
    default void await(CompletionStage<?> stage) {
        throw new IllegalStateException("No running instruction");
    }

    /** Stops the current chain without changing event cancellation. Each tick group has its own chain. */
    default void stop() {
        throw new IllegalStateException("No running instruction");
    }
}
