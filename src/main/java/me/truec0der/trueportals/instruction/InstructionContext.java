package me.truec0der.trueportals.instruction;

import me.truec0der.trueportals.placeholder.PlaceholderResolver;
import me.truec0der.trueportals.portal.PortalTrigger;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public record InstructionContext(Entity entity, PortalPreset preset, PortalTrigger trigger, Runnable cancelEvent) {
    public Player getPlayer() {
        return entity instanceof Player player ? player : null;
    }

    public String resolvePlaceholders(String text) {
        return PlaceholderResolver.resolve(text, this);
    }

    public void cancelOriginalEvent() {
        cancelEvent.run();
    }
}
