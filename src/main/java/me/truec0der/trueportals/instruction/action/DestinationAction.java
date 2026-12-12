package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionAction;
import me.truec0der.trueportals.instruction.InstructionBehaviour;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.instruction.argument.InstructionArgumentType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;

import java.util.List;
import java.util.Set;

public final class DestinationAction extends InstructionAction {
    public DestinationAction() {
        super("destination", List.of(
                InstructionArgument.required("x", InstructionArgumentType.DOUBLE),
                InstructionArgument.required("y", InstructionArgumentType.DOUBLE),
                InstructionArgument.required("z", InstructionArgumentType.DOUBLE),
                InstructionArgument.optional("world", InstructionArgumentType.STRING),
                InstructionArgument.optional("yaw", InstructionArgumentType.FLOAT),
                InstructionArgument.optional("pitch", InstructionArgumentType.FLOAT)
        ), Set.of(InstructionBehaviour.CANCEL_EVENT), Bypass.DESTINATION, DestinationAction::execute);
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        Entity entity = context.getEntity();
        if (entity == null) return;
        String name = instruction.get("world", String.class);
        World world = name == null ? entity.getWorld() : Bukkit.getWorld(name);
        if (world == null) return;
        Location current = entity.getLocation();
        entity.teleport(
                new Location(
                        world,
                        instruction.get("x", Double.class),
                        instruction.get("y", Double.class),
                        instruction.get("z", Double.class),
                        instruction.getOptional("yaw", Float.class).orElse(current.getYaw()),
                        instruction.getOptional("pitch", Float.class).orElse(current.getPitch())
                )
        );
    }
}
