package me.truec0der.trueportals.impl.service.portal;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.instruction.InstructionExecutor;
import me.truec0der.trueportals.interfaces.service.portal.PortalService;
import me.truec0der.trueportals.portal.PortalTrigger;
import me.truec0der.trueportals.portal.PortalType;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class PortalServiceImpl implements PortalService {
    private final ReloadService settings;
    private final InstructionExecutor executor;

    @Override
    public void enter(Environment portalType, InstructionContext context) {
        var config = settings.current().main();
        boolean enabled = context.getPlayer() != null ? config.isWorksPlayers() : config.isWorksEntities();
        if (enabled) executePreset(portalType, PortalTrigger.ENTER, context);
    }

    @Override
    public void activate(Environment portalType, InstructionContext context) {
        executePreset(portalType, PortalTrigger.ACTIVATE, context);
    }

    private void executePreset(Environment type, PortalTrigger trigger, InstructionContext context) {
        var preset = settings.current().presets().vanilla(PortalType.fromKey(type.name()));
        if (preset == null) return;
        Player player = context.getPlayer();
        boolean bypassCancel = player != null && (player.hasPermission("trueportals.except.portal." + preset.id())
                || (trigger == PortalTrigger.ENTER && player.hasPermission("trueportals.except.portal")));
        boolean bypassDestination = player != null && player.hasPermission("trueportals.except.destination");
        executor.execute(preset.instructions(trigger, bypassCancel, bypassDestination), context);
    }
}
