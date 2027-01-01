package me.truec0der.trueportals.instruction.action;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType;
import me.truec0der.trueportals.api.portal.PortalRegion;
import me.truec0der.trueportals.api.portal.PortalType;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.DOUBLE;
import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.FLOAT;
import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.INTEGER;
import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.STRING;

public final class ParticleAction extends InstructionAction {
    private enum Shape { OUTLINE, FILL, CENTER }

    private static final InstructionArgumentType<Color> HEX_COLOR = new InstructionArgumentType<>(Color.class, value -> {
        if (!value.matches("#?[0-9a-fA-F]{6}")) throw new IllegalArgumentException("Expected a color in #RRGGBB format");
        return Color.fromRGB(Integer.parseInt(value.replace("#", ""), 16));
    });
    private static final InstructionArgument<Particle> TYPE =
            new InstructionArgumentType<>(Particle.class, ParticleAction::parseParticle).required("type");
    private static final InstructionArgument<Shape> SHAPE = new InstructionArgumentType<>(Shape.class, value ->
            switch (value.toLowerCase(Locale.ROOT)) {
                case "outline" -> Shape.OUTLINE;
                case "fill" -> Shape.FILL;
                case "center" -> Shape.CENTER;
                default -> throw new IllegalArgumentException("Expected outline, fill or center");
            }).optional("shape");
    private static final InstructionArgument<Double> INSET = DOUBLE.optional("inset");
    private static final InstructionArgument<Integer> COUNT = INTEGER.optional("count");
    private static final InstructionArgument<Double> OFFSET_X = DOUBLE.optional("offset-x");
    private static final InstructionArgument<Double> OFFSET_Y = DOUBLE.optional("offset-y");
    private static final InstructionArgument<Double> OFFSET_Z = DOUBLE.optional("offset-z");
    private static final InstructionArgument<Double> SPEED = DOUBLE.optional("speed");
    private static final InstructionArgument<Color> COLOR = HEX_COLOR.optional("color");
    private static final InstructionArgument<Color> TO_COLOR = HEX_COLOR.optional("to-color");
    private static final InstructionArgument<Float> SIZE = FLOAT.optional("size");
    private static final InstructionArgument<String> WORLD = STRING.optional("world").placeholders(false);
    private static final InstructionArgument<Double> X = DOUBLE.optional("x");
    private static final InstructionArgument<Double> Y = DOUBLE.optional("y");
    private static final InstructionArgument<Double> Z = DOUBLE.optional("z");

    public ParticleAction() {
        super("particle", List.of(TYPE, SHAPE, INSET, COUNT, WORLD, X, Y, Z, OFFSET_X, OFFSET_Y, OFFSET_Z,
                SPEED, COLOR, TO_COLOR, SIZE), ParticleAction::execute);
    }

    private static Particle parseParticle(String value) {
        try {
            return Particle.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown particle '" + value + "'");
        }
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
        Double inset = instruction.get(INSET);
        if (inset != null && (!Double.isFinite(inset) || inset < 0)) {
            throw new IllegalArgumentException("inset must be a non-negative finite number");
        }
        if (instruction.hasArgument(INSET) && instruction.get(SHAPE) == Shape.CENTER) {
            throw new IllegalArgumentException("inset is only available for outline and fill");
        }
        for (var argument : List.of(OFFSET_X, OFFSET_Y, OFFSET_Z, SPEED)) {
            Double value = instruction.get(argument);
            if (value != null && (value < 0 || !Float.isFinite(value.floatValue()))) {
                throw new IllegalArgumentException(argument.key() + " must be a non-negative finite number");
            }
        }
        Float size = instruction.get(SIZE);
        if (size != null && (!Float.isFinite(size) || size < 0.01f || size > 4)) {
            throw new IllegalArgumentException("particle size must be between 0.01 and 4");
        }
        validateColor(instruction);

        String world = instruction.get(WORLD);
        boolean x = instruction.hasArgument(X);
        boolean y = instruction.hasArgument(Y);
        boolean z = instruction.hasArgument(Z);
        if (type == PortalType.REGION && world == null && !x && !y && !z) return;
        if (world == null || world.isBlank() || !x || !y || !z) {
            throw new IllegalArgumentException("A particle point requires world, x, y and z");
        }
        if (instruction.hasArgument(SHAPE) || instruction.hasArgument(INSET)) {
            throw new IllegalArgumentException("shape and inset require a region without point coordinates");
        }
    }

    private static void validateColor(Instruction instruction) {
        Particle particle = instruction.get(TYPE);
        if (particle == null) return;
        Class<?> data = particle.getDataType();
        if (data == Particle.DustTransition.class) {
            if (!instruction.hasArgument(COLOR) || !instruction.hasArgument(TO_COLOR)) {
                throw new IllegalArgumentException(particle + " requires color and to-color");
            }
            return;
        }
        if (instruction.hasArgument(TO_COLOR)) {
            throw new IllegalArgumentException("to-color requires DUST_COLOR_TRANSITION");
        }
        if (data == Particle.DustOptions.class) return;
        if (data != Void.class) throw new IllegalArgumentException(particle + " requires extra particle data");
        if (instruction.hasArgument(COLOR) || instruction.hasArgument(SIZE)) {
            throw new IllegalArgumentException(particle + " does not support color or size");
        }
    }

    private static void execute(Instruction instruction, InstructionContext context) {
        String name = instruction.get(WORLD);
        PortalRegion region = context.portal().region();
        World world = Bukkit.getWorld(name == null ? region.world() : name);
        if (world == null || world.getPlayerCount() == 0) return;

        int count = instruction.getOptional(COUNT).orElse(name == null ? 24 : 1);
        var effect = new Effect(world, instruction.get(TYPE), instruction.getOptional(OFFSET_X).orElse(0.0),
                instruction.getOptional(OFFSET_Y).orElse(0.0), instruction.getOptional(OFFSET_Z).orElse(0.0),
                instruction.getOptional(SPEED).orElse(0.0), dust(instruction));
        if (name != null) {
            effect.spawn(count, instruction.get(X), instruction.get(Y), instruction.get(Z));
            return;
        }
        draw(effect, region, instruction.getOptional(SHAPE).orElse(Shape.OUTLINE), count,
                instruction.getOptional(INSET).orElse(0.0));
    }

    private static Particle.DustOptions dust(Instruction instruction) {
        Class<?> data = instruction.get(TYPE).getDataType();
        if (data == Void.class) return null;
        float size = instruction.getOptional(SIZE).orElse(1f);
        if (data == Particle.DustTransition.class) {
            return new Particle.DustTransition(instruction.get(COLOR), instruction.get(TO_COLOR), size);
        }
        return new Particle.DustOptions(instruction.getOptional(COLOR).orElse(Color.RED), size);
    }

    private static void draw(Effect effect, PortalRegion region, Shape shape, int count, double inset) {
        Axis x = Axis.inset(region.minX(), region.maxX(), inset);
        Axis y = Axis.inset(region.minY(), region.maxY(), inset);
        Axis z = Axis.inset(region.minZ(), region.maxZ(), inset);
        if (shape == Shape.CENTER || (x.fixed() && y.fixed() && z.fixed())) {
            effect.spawn(count, x.at(0.5), y.at(0.5), z.at(0.5));
            return;
        }
        if (shape == Shape.FILL) {
            for (int i = 0; i < count; i++) {
                effect.spawn(1, x.random(), y.random(), z.random());
            }
            return;
        }
        int xEdges = x.fixed() ? 0 : y.sides() * z.sides();
        int yEdges = y.fixed() ? 0 : x.sides() * z.sides();
        int zEdges = z.fixed() ? 0 : x.sides() * y.sides();
        for (int i = 0; i < count; i++) {
            double position = (i + 0.5) * (xEdges + yEdges + zEdges) / count;
            int edge = (int) position;
            double t = position - edge;
            if (edge < xEdges) {
                effect.spawn(1, x.at(t), y.at(edge % y.sides()), z.at(edge / y.sides()));
            } else if (edge < xEdges + yEdges) {
                edge -= xEdges;
                effect.spawn(1, x.at(edge % x.sides()), y.at(t), z.at(edge / x.sides()));
            } else {
                edge -= xEdges + yEdges;
                effect.spawn(1, x.at(edge % x.sides()), y.at(edge / x.sides()), z.at(t));
            }
        }
    }

    private record Axis(double min, double max) {
        static Axis inset(int first, int last, double inset) {
            double end = last + 1.0;
            double margin = Math.min(inset, (end - first) / 2);
            return new Axis(first + margin, end - margin);
        }

        boolean fixed() {
            return min == max;
        }

        int sides() {
            return fixed() ? 1 : 2;
        }

        double at(double t) {
            return min + t * (max - min);
        }

        double random() {
            return fixed() ? min : ThreadLocalRandom.current().nextDouble(min, max);
        }
    }

    private record Effect(World world, Particle type, double offsetX, double offsetY, double offsetZ,
                          double speed, Particle.DustOptions data) {
        void spawn(int count, double x, double y, double z) {
            if (!world.isChunkLoaded(Location.locToBlock(x) >> 4, Location.locToBlock(z) >> 4)) return;
            world.spawnParticle(type, x, y, z, count, offsetX, offsetY, offsetZ, speed, data, false);
        }
    }
}
