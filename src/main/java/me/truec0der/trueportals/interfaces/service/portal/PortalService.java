package me.truec0der.trueportals.interfaces.service.portal;

import me.truec0der.trueportals.instruction.InstructionContext;
import org.bukkit.World.Environment;

public interface PortalService {
    void enter(Environment portalType, InstructionContext context);

    void activate(Environment portalType, InstructionContext context);
}
