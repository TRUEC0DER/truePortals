package me.truec0der.trueportals.api.instruction;

import me.truec0der.trueportals.api.portal.Portal;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public interface InstructionContext {
    @Nullable Entity entity();

    Portal portal();

    PortalTrigger trigger();

    default @Nullable Player getPlayer() {
        return entity() instanceof Player player ? player : null;
    }

    String resolvePlaceholders(String text);
}
