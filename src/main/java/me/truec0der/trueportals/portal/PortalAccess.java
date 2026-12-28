package me.truec0der.trueportals.portal;

import lombok.experimental.UtilityClass;
import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionAction.Bypass;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import me.truec0der.trueportals.portal.preset.PortalPresetGroup;
import org.bukkit.entity.Player;

import java.util.List;

@UtilityClass
class PortalAccess {
    List<Instruction> instructions(InstructionContext context) {
        PortalPreset preset = context.preset();
        PortalTrigger trigger = context.trigger();
        Player player = context.getPlayer();
        boolean bypassPortal = player != null && (player.hasPermission("trueportals.except.portal." + preset.id())
                || (trigger == PortalTrigger.ENTER && player.hasPermission("trueportals.except.portal")));
        boolean bypassDestination = player != null && player.hasPermission("trueportals.except.destination");

        return preset.groups(trigger).stream()
                .filter(PortalPresetGroup::enabled)
                .filter(group -> group.permission() == null || (player != null && player.hasPermission(group.permission())))
                .filter(group -> !bypassPortal || !group.restrictsPortal())
                .flatMap(group -> group.instructions().stream())
                .filter(instruction -> !bypassDestination || instruction.getAction().getBypass() != Bypass.DESTINATION)
                .toList();
    }
}
