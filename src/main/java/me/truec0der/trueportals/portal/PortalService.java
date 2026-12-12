package me.truec0der.trueportals.portal;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.config.MainConfig;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.instruction.InstructionExecutor;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public final class PortalService {
    private final ReloadService settings;
    private final InstructionExecutor executor;

    public void enter(PortalType type, Entity entity, Runnable cancelEvent) {
        execute(settings.current().presets().vanilla(type), PortalTrigger.ENTER, entity, cancelEvent);
    }

    public void activate(PortalType type, Entity entity, Runnable cancelEvent) {
        execute(settings.current().presets().vanilla(type), PortalTrigger.ACTIVATE, entity, cancelEvent);
    }

    private void execute(PortalPreset preset, PortalTrigger trigger, Entity entity, Runnable cancelEvent) {
        if (preset == null) return;
        InstructionContext context = new InstructionContext(entity, preset, trigger, cancelEvent);
        Player player = context.getPlayer();
        if (trigger == PortalTrigger.ENTER) {
            MainConfig config = settings.current().main();
            boolean enabled = player == null ? config.isWorksEntities() : config.isWorksPlayers();
            if (!enabled) return;
        }

        boolean bypassPortal = player != null && (player.hasPermission("trueportals.except.portal." + preset.id())
                || (trigger == PortalTrigger.ENTER && player.hasPermission("trueportals.except.portal")));
        boolean bypassDestination = player != null && player.hasPermission("trueportals.except.destination");

        executor.execute(preset.instructions(trigger, bypassPortal, bypassDestination), context);
    }
}
