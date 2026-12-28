package me.truec0der.trueportals.portal.preset;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction.Bypass;
import me.truec0der.trueportals.api.portal.PortalGroup;

import java.util.List;

public record PortalPresetGroup(String id, boolean enabled, String permission, List<Instruction> instructions) implements PortalGroup {
    public PortalPresetGroup {
        instructions = List.copyOf(instructions);
    }

    public boolean restrictsPortal() {
        return instructions.stream().anyMatch(instruction -> instruction.getAction().getBypass() == Bypass.PORTAL);
    }
}
