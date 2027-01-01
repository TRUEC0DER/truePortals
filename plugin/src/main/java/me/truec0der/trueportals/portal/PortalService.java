package me.truec0der.trueportals.portal;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.api.portal.PortalType;
import me.truec0der.trueportals.config.MainConfig;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.instruction.InstructionChain;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;

@RequiredArgsConstructor
public final class PortalService {
    private final ReloadService settings;

    public void handle(PortalType type, PortalTrigger trigger, Entity entity, Cancellable event) {
        PortalPreset preset = settings.current().presets().vanilla(type);
        if (preset == null) return;

        var context = new PortalContext(entity, preset, trigger);
        InstructionChain chain = prepare(context);
        if (chain.cancelEvent()) event.setCancelled(true);
        settings.getScheduler().execute(chain, context);
    }

    public InstructionChain prepare(PortalContext context) {
        if (context.trigger() == PortalTrigger.ENTER) {
            MainConfig config = settings.current().main();
            boolean enabled = context.getPlayer() == null ? config.isWorksEntities() : config.isWorksPlayers();
            if (!enabled) return InstructionChain.EMPTY;
        }

        return InstructionChain.prepare(PortalAccess.instructions(context));
    }
}
