package me.truec0der.trueportals.impl.service.portal;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.config.PortalPresets;
import me.truec0der.trueportals.config.PortalPresets.Trigger;
import me.truec0der.trueportals.config.configs.MainConfig;
import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.instruction.InstructionExecutor;
import me.truec0der.trueportals.interfaces.service.portal.PortalService;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

import java.util.List;

@RequiredArgsConstructor
public class PortalServiceImpl implements PortalService {
    private final MainConfig config;
    private final PortalPresets presets;
    private final InstructionExecutor executor;

    @Override
    public void enter(Environment portalType, InstructionContext context) {
        boolean enabled = context.getPlayer() != null ? config.isWorksPlayers() : config.isWorksEntities();
        if (enabled) executePreset(portalType, Trigger.ENTER, context);
    }

    @Override
    public void activate(Environment portalType, InstructionContext context) {
        executePreset(portalType, Trigger.ACTIVATE, context);
    }

    private void executePreset(Environment type, Trigger trigger, InstructionContext context) {
        PortalPresets.Preset preset = presets.get(type);
        if (preset == null) return;
        Player player = context.getPlayer();
        boolean bypassCancel = player != null && (player.hasPermission("trueportals.except.portal." + preset.id())
                || (trigger == Trigger.ENTER && player.hasPermission("trueportals.except.portal")));
        List<Instruction> chain = preset.chain(trigger, group -> !bypassCancel
                || group.instructions().stream()
                .map(instruction -> instruction.getAction().getKey())
                .noneMatch(key -> key.equals("cancel") || key.equals("cancel-event")));
        if (chain.isEmpty()) return;

        if (player != null && player.hasPermission("trueportals.except.destination")) {
            chain = chain.stream()
                    .filter(instruction -> !instruction.getAction().getKey().equals("destination"))
                    .toList();
        }
        executor.execute(chain, context);
    }
}
