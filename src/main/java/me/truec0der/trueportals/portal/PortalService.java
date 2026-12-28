package me.truec0der.trueportals.portal;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.config.MainConfig;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.instruction.InstructionChain;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;

@RequiredArgsConstructor
public final class PortalService {
    private final ReloadService settings;

    public void handle(PortalType type, PortalTrigger trigger, Entity entity, Cancellable event) {
        PortalPreset preset = settings.current().presets().vanilla(type);
        if (preset == null) return;

        var context = new InstructionContext(entity, preset, trigger);
        InstructionChain chain = prepare(context);
        if (chain.cancelEvent()) event.setCancelled(true);
        chain.execute(context);
    }

    public InstructionChain prepare(InstructionContext context) {
        PortalPreset preset = context.preset();
        PortalTrigger trigger = context.trigger();
        Player player = context.getPlayer();
        if (trigger == PortalTrigger.ENTER) {
            MainConfig config = settings.current().main();
            boolean enabled = player == null ? config.isWorksEntities() : config.isWorksPlayers();
            if (!enabled) return InstructionChain.EMPTY;
        }

        boolean bypassPortal = player != null && (player.hasPermission("trueportals.except.portal." + preset.id())
                || (trigger == PortalTrigger.ENTER && player.hasPermission("trueportals.except.portal")));
        boolean bypassDestination = player != null && player.hasPermission("trueportals.except.destination");

        return InstructionChain.prepare(preset.instructions(trigger, bypassPortal, bypassDestination));
    }
}
