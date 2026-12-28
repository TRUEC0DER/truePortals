package me.truec0der.trueportals.portal.preset;

import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionAction.Bypass;

import java.util.List;

public record PortalPresetGroup(String id, boolean enabled, String permission, List<Instruction> instructions) {
    public PortalPresetGroup {
        instructions = List.copyOf(instructions);
    }

    public boolean restrictsPortal() {
        return instructions.stream().anyMatch(instruction -> instruction.getAction().getBypass() == Bypass.PORTAL);
    }
}
