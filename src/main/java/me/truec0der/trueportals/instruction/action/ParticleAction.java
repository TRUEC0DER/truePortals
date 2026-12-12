package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionAction;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.instruction.argument.InstructionArgumentType;
import me.truec0der.trueportals.portal.PortalType;
import me.truec0der.trueportals.portal.region.PortalRegion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;

import java.util.List;

public final class ParticleAction extends InstructionAction {
    public ParticleAction() {
        super("particle", List.of(
                InstructionArgument.required("type", InstructionArgumentType.PARTICLE),
                InstructionArgument.optional("count", InstructionArgumentType.INTEGER),
                InstructionArgument.optional("world", InstructionArgumentType.STRING),
                InstructionArgument.optional("x", InstructionArgumentType.DOUBLE),
                InstructionArgument.optional("y", InstructionArgumentType.DOUBLE),
                InstructionArgument.optional("z", InstructionArgumentType.DOUBLE)
        ), ParticleAction::execute);
    }

    @Override
    public void validate(Instruction instruction, PortalType type) {
        Integer count = instruction.get("count", Integer.class);
        if (count != null && (count < 1 || count > 256)) {
            throw new IllegalArgumentException("particle count must be between 1 and 256");
        }

        String world = instruction.get("world", String.class);
        var args = instruction.getParsedArguments().keySet();
        var coordinates = List.of("x", "y", "z");
        if (type == PortalType.REGION && world == null && coordinates.stream().noneMatch(args::contains)) return;
        if (world == null || world.isBlank() || !args.containsAll(coordinates)) {
            throw new IllegalArgumentException("A particle point requires world, x, y and z");
        }
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        String name = instruction.get("world", String.class);
        PortalRegion region = context.preset().region();
        World world = Bukkit.getWorld(name == null ? region.world() : name);
        if (world == null || world.getPlayerCount() == 0) return;

        Particle particle = instruction.get("type", Particle.class);
        int count = instruction.getOptional("count", Integer.class).orElse(name == null ? 24 : 1);
        if (name == null) {
            outline(world, region, particle, count);
        } else {
            spawn(world, particle, count, instruction.get("x", Double.class),
                    instruction.get("y", Double.class), instruction.get("z", Double.class));
        }
    }

    private static void outline(World world, PortalRegion region, Particle particle, int count) {
        double x0 = region.minX(), x1 = region.maxX() + 1.0;
        double y0 = region.minY(), y1 = region.maxY() + 1.0;
        double z0 = region.minZ(), z1 = region.maxZ() + 1.0;
        for (int i = 0; i < count; i++) {
            double position = (i + 0.5) * 12 / count;
            int edge = (int) position;
            double t = position - edge;
            boolean first = edge % 2 == 0;
            boolean second = edge % 4 < 2;
            switch (edge / 4) {
                case 0 -> spawn(world, particle, 1, x0 + t * (x1 - x0), first ? y0 : y1, second ? z0 : z1);
                case 1 -> spawn(world, particle, 1, first ? x0 : x1, y0 + t * (y1 - y0), second ? z0 : z1);
                case 2 -> spawn(world, particle, 1, first ? x0 : x1, second ? y0 : y1, z0 + t * (z1 - z0));
            }
        }
    }

    private static void spawn(World world, Particle particle, int count, double x, double y, double z) {
        if (!world.isChunkLoaded(Location.locToBlock(x) >> 4, Location.locToBlock(z) >> 4)) return;
        world.spawnParticle(particle, x, y, z, count, 0, 0, 0, 0, null, false);
    }
}
