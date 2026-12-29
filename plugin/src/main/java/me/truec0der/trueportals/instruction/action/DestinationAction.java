package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionBehaviour;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;

import java.util.List;
import java.util.Set;

import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.DOUBLE;
import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.FLOAT;
import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.STRING;

public final class DestinationAction extends InstructionAction {
    private static final InstructionArgument<Double> X = DOUBLE.required("x");
    private static final InstructionArgument<Double> Y = DOUBLE.required("y");
    private static final InstructionArgument<Double> Z = DOUBLE.required("z");
    private static final InstructionArgument<String> WORLD = STRING.optional("world").placeholders(false);
    private static final InstructionArgument<Float> YAW = FLOAT.optional("yaw");
    private static final InstructionArgument<Float> PITCH = FLOAT.optional("pitch");

    public DestinationAction() {
        super("destination", List.of(X, Y, Z, WORLD, YAW, PITCH),
                Set.of(InstructionBehaviour.CANCEL_EVENT), DestinationAction::execute);
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        Entity entity = context.entity();
        if (entity == null) return;
        String name = instruction.get(WORLD);
        World world = name == null ? entity.getWorld() : Bukkit.getWorld(name);
        if (world == null) return;
        Location current = entity.getLocation();
        entity.teleport(
                new Location(
                        world,
                        instruction.get(X),
                        instruction.get(Y),
                        instruction.get(Z),
                        instruction.getOptional(YAW).orElse(current.getYaw()),
                        instruction.getOptional(PITCH).orElse(current.getPitch())
                )
        );
    }
}
