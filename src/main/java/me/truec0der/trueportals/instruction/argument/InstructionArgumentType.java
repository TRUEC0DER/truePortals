package me.truec0der.trueportals.instruction.argument;

import org.bukkit.Particle;

import java.util.Locale;

public enum InstructionArgumentType {
    STRING,
    INTEGER,
    DOUBLE,
    FLOAT,
    COMMAND_SENDER,
    PARTICLE;

    public Object parse(String value) {
        return switch (this) {
            case STRING -> value;
            case PARTICLE -> {
                Particle particle;
                try {
                    particle = Particle.valueOf(value.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("unknown particle '" + value + "'");
                }
                if (particle.getDataType() != Void.class) {
                    throw new IllegalArgumentException(particle + " requires extra particle data");
                }
                yield particle;
            }
            case COMMAND_SENDER -> {
                if (!value.equals("console") && !value.equals("player")) {
                    throw new IllegalArgumentException("expected 'console' or 'player'");
                }
                yield value;
            }
            case INTEGER -> Integer.parseInt(value);
            case DOUBLE -> {
                double number = Double.parseDouble(value);
                if (!Double.isFinite(number)) throw new NumberFormatException(value);
                yield number;
            }
            case FLOAT -> {
                float number = Float.parseFloat(value);
                if (!Float.isFinite(number)) throw new NumberFormatException(value);
                yield number;
            }
        };
    }
}
