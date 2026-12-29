package me.truec0der.trueportals.portal.preset;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionAction.Bypass;
import me.truec0der.trueportals.api.portal.PortalGroup;
import me.truec0der.trueportals.api.portal.PortalGroupDefinition;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.api.portal.PortalType;
import me.truec0der.trueportals.instruction.InstructionParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public record PortalPresetGroup(String id, boolean enabled, String permission,
                                List<Instruction> instructions) implements PortalGroup {
    public PortalPresetGroup {
        instructions = List.copyOf(instructions);
    }

    static PortalPresetGroup parse(PortalGroupDefinition group, PortalType type, PortalTrigger trigger,
                                   InstructionParser parser, String at) {
        validatePermission(group.permission(), trigger, at + ".permission");

        List<Instruction> instructions = new ArrayList<>();
        for (var step : group.steps()) {
            try {
                Instruction instruction = prepare(step, parser);
                instruction.getAction().validate(instruction, type);
                instructions.add(instruction);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(at + ".run[" + instructions.size() + "]: " + e.getMessage(), e);
            }
        }
        return new PortalPresetGroup(group.id(), group.enabled(), group.permission(), instructions);
    }

    private static Instruction prepare(PortalGroupDefinition.Step step, InstructionParser parser) {
        if (step instanceof PortalGroupDefinition.Line line) return parser.parseOrThrow(line.text());
        if (step instanceof PortalGroupDefinition.Prepared prepared) return prepared.instruction();
        var handler = (PortalGroupDefinition.Handler) step;
        var action = new InstructionAction("callback", List.of(), (instruction, context) -> handler.action().accept(context));
        return new Instruction(action, Map.of());
    }

    private static void validatePermission(String permission, PortalTrigger trigger, String at) {
        if (permission == null) return;
        if (trigger == PortalTrigger.TICK) {
            throw new IllegalArgumentException(at + " cannot be used on a timer without a player");
        }
        if (permission.isEmpty() || permission.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException(at + " must be a non-empty permission name without spaces");
        }
    }

    public boolean restrictsPortal() {
        return instructions.stream().anyMatch(instruction -> instruction.getAction().getBypass() == Bypass.PORTAL);
    }
}
