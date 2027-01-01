package me.truec0der.trueportals.portal.region;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.api.portal.PortalRegion;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.instruction.InstructionChain;
import me.truec0der.trueportals.portal.PortalContext;
import me.truec0der.trueportals.portal.PortalService;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public final class RegionListener implements Listener {
    private final Plugin plugin;
    private final ReloadService settings;
    private final PortalService portals;

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        checkEntry(event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        checkEntry(event);
    }

    private void checkEntry(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || to.getWorld() == null || sameBlock(from, to)) return;

        var state = settings.current();
        if (!state.main().isWorksPlayers()) return;
        List<PortalPreset> regions = state.presets().regions(to.getWorld().getName());
        if (regions.isEmpty()) return;

        Player player = event.getPlayer();
        List<Runnable> pending = new ArrayList<>();
        for (PortalPreset preset : regions) {
            PortalRegion region = preset.region();
            if (!region.contains(to) || region.contains(from)) continue;
            if (settings.getScheduler().isExecuting(player, preset)) continue;

            var context = new PortalContext(player, preset, PortalTrigger.ENTER);
            InstructionChain chain = portals.prepare(context);
            if (chain.cancelEvent()) event.setCancelled(true);
            if (!chain.instructions().isEmpty()) pending.add(() -> runActions(chain, context));
        }
        if (pending.isEmpty()) return;

        boolean cancelledHere = event.isCancelled();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;
            if (!cancelledHere && (event.isCancelled() || event.getTo() == null || !sameBlock(to, event.getTo()))) return;
            pending.forEach(Runnable::run);
        });
    }

    private boolean sameBlock(Location from, Location to) {
        return from.getWorld() == to.getWorld() && from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY() && from.getBlockZ() == to.getBlockZ();
    }

    private void runActions(InstructionChain chain, PortalContext context) {
        PortalPreset preset = context.portal();
        if (settings.current().presets().find(preset.id()) != preset) return;
        settings.getScheduler().execute(chain, context);
    }
}
