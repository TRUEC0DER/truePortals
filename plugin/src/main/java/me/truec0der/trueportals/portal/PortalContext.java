package me.truec0der.trueportals.portal;

import me.truec0der.trueportals.api.instruction.InstructionContext;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.placeholder.PlaceholderResolver;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import org.bukkit.entity.Entity;

public record PortalContext(Entity entity, PortalPreset portal, PortalTrigger trigger) implements InstructionContext {
    @Override
    public String resolvePlaceholders(String text) {
        return PlaceholderResolver.resolve(text, this);
    }
}
