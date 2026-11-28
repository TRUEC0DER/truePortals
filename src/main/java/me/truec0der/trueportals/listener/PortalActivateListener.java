package me.truec0der.trueportals.listener;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.interfaces.service.portal.PortalService;
import org.bukkit.Material;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.EndPortalFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.PortalCreateEvent;

@RequiredArgsConstructor
public class PortalActivateListener implements Listener {
    private final PortalService portalService;

    @EventHandler(ignoreCancelled = true)
    private void onPlayerActivateEndPortal(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getItem() == null ||
                event.getItem().getType() != Material.ENDER_EYE || block == null ||
                !(block.getBlockData() instanceof EndPortalFrame frame) || frame.hasEye()) return;

        portalService.activate(Environment.THE_END, new InstructionContext(event.getPlayer(), () -> event.setCancelled(true)));
    }

    @EventHandler(ignoreCancelled = true)
    private void onActivateNetherPortal(PortalCreateEvent event) {
        if (event.getReason() != PortalCreateEvent.CreateReason.FIRE) return;
        portalService.activate(Environment.NETHER, new InstructionContext(event.getEntity(), () -> event.setCancelled(true)));
    }
}
