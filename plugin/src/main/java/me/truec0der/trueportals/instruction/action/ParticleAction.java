package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType;
import me.truec0der.trueportals.api.portal.PortalRegion;
import me.truec0der.trueportals.api.portal.PortalType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;

import java.util.List;
import java.util.Locale;

import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.DOUBLE;
import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.INTEGER;
import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.STRING;

public final class ParticleAction extends InstructionAction {
    private static final InstructionArgument<Particle> TYPE =
            new InstructionArgumentType<>(Particle.class, ParticleAction::parseParticle).required("type");
    private static final InstructionArgument<Integer> COUNT = INTEGER.optional("count");
    private static final InstructionArgument<String> WORLD = STRING.optional("world").placeholders(false);
    private static final InstructionArgument<Double> X = DOUBLE.optional("x");
    private static final InstructionArgument<Double> Y = DOUBLE.optional("y");
    private static final InstructionArgument<Double> Z = DOUBLE.optional("z");

    public ParticleAction() {
        super("particle", List.of(TYPE, COUNT, WORLD, X, Y, Z), ParticleAction::execute);
    }

    private static Particle parseParticle(String value) {
        Particle particle;
        try {
            particle = Particle.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown particle '" + value + "'");
        }
        if (particle.getDataType() != Void.class) {
            throw new IllegalArgumentException(particle + " requires extra particle data");
        }
        return particle;
    }

    @Override
    public void validateTemplate(Instruction instruction, PortalType type) {
        validate(instruction, type);
    }

    @Override
    public void validate(Instruction instruction, PortalType type) {
        Integer count = instruction.get(COUNT);
        if (count != null && (count < 1 || count > 256)) {
            throw new IllegalArgumentException("particle count must be between 1 and 256");
        }

        String world = instruction.get(WORLD);
        boolean x = instruction.hasArgument(X);
        boolean y = instruction.hasArgument(Y);
        boolean z = instruction.hasArgument(Z);
        if (type == PortalType.REGION && world == null && !x && !y && !z) return;
        if (world == null || world.isBlank() || !x || !y || !z) {
            throw new IllegalArgumentException("A particle point requires world, x, y and z");
        }
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        String name = instruction.get(WORLD);
        PortalRegion region = context.portal().region();
        World world = Bukkit.getWorld(name == null ? region.world() : name);
        if (world == null || world.getPlayerCount() == 0) return;

        Particle particle = instruction.get(TYPE);
        int count = instruction.getOptional(COUNT).orElse(name == null ? 24 : 1);
        if (name == null) {
            outline(world, region, particle, count);
        } else {
            spawn(world, particle, count, instruction.get(X), instruction.get(Y), instruction.get(Z));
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
