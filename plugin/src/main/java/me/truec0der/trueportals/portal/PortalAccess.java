package me.truec0der.trueportals.portal;

import lombok.experimental.UtilityClass;
import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.portal.preset.PortalPresetGroup;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Stream;

@UtilityClass
class PortalAccess {
    List<Instruction> instructions(PortalContext context) {
        return groups(context).flatMap(group -> instructions(context, group)).toList();
    }

    Stream<PortalPresetGroup> groups(PortalContext context) {
        Player player = context.getPlayer();
        return context.portal().groups(context.trigger()).stream()
                .filter(PortalPresetGroup::enabled)
                .filter(group -> group.permission() == null || (player != null && player.hasPermission(group.permission())))
                .filter(group -> group.bypassPermission() == null || player == null || !player.hasPermission(group.bypassPermission()));
    }

    Stream<Instruction> instructions(PortalContext context, PortalPresetGroup group) {
        return group.instructions().stream().filter(instruction -> instruction.getAction().appliesTo(context));
    }
}
