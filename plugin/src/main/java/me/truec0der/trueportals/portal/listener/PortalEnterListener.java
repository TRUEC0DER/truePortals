package me.truec0der.trueportals.portal.listener;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.api.portal.PortalType;
import me.truec0der.trueportals.portal.PortalService;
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
        PortalType type = switch (event.getCause()) {
            case NETHER_PORTAL -> PortalType.NETHER;
            case END_PORTAL -> PortalType.THE_END;
            default -> portalType(environment(event.getFrom()), environment(event.getTo()));
        };
        if (type != null) portalService.handle(type, PortalTrigger.ENTER, event.getPlayer(), event);
    }

    @EventHandler(ignoreCancelled = true)
    private void onEntityPortal(EntityPortalEvent event) {
        Environment from = environment(event.getFrom());
        Environment to = environment(event.getTo());
        PortalType type = portalType(from, to);
        if (type != null) portalService.handle(type, PortalTrigger.ENTER, event.getEntity(), event);
    }

    private static PortalType portalType(Environment from, Environment to) {
        if (to == Environment.THE_END) return PortalType.THE_END;
        if (to == Environment.NETHER) return PortalType.NETHER;
        if (from == Environment.THE_END) return PortalType.THE_END;
        if (from == Environment.NETHER) return PortalType.NETHER;
        return null;
    }

    private static Environment environment(Location location) {
        return location == null || location.getWorld() == null ? null : location.getWorld().getEnvironment();
    }
}
