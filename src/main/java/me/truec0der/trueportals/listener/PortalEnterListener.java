package me.truec0der.trueportals.listener;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.interfaces.service.portal.PortalService;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerPortalEvent;

@RequiredArgsConstructor
public class PortalEnterListener implements Listener {
    private final PortalService portalService;

    @EventHandler(ignoreCancelled = true)
    private void onPlayerPortal(PlayerPortalEvent event) {
        Environment type = switch (event.getCause()) {
            case NETHER_PORTAL -> Environment.NETHER;
            case END_PORTAL -> Environment.THE_END;
            default -> portalType(environment(event.getFrom()), environment(event.getTo()));
        };
        if (type != null) portalService.enter(type, new InstructionContext(event.getPlayer(), () -> event.setCancelled(true)));
    }

    @EventHandler(ignoreCancelled = true)
    private void onEntityPortal(EntityPortalEvent event) {
        Environment from = environment(event.getFrom());
        Environment to = environment(event.getTo());
        Environment type = portalType(from, to);
        if (type != null) portalService.enter(type, new InstructionContext(event.getEntity(), () -> event.setCancelled(true)));
    }

    private static Environment portalType(Environment from, Environment to) {
        if (to == Environment.THE_END || to == Environment.NETHER) return to;
        if (from == Environment.THE_END || from == Environment.NETHER) return from;
        return null;
    }

    private static Environment environment(Location location) {
        return location == null || location.getWorld() == null ? null : location.getWorld().getEnvironment();
    }
}
