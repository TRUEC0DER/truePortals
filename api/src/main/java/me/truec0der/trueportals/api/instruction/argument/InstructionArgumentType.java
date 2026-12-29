package me.truec0der.trueportals.api.instruction.argument;

import java.util.function.Function;

/**
 * Reusable parser for required and optional arguments.
 * @param <T> parsed value type
 * @param type runtime value class
 * @param parser converts text to a value or throws {@link IllegalArgumentException}
 */
public record InstructionArgumentType<T>(Class<T> type, Function<String, T> parser) {
    /** Text passed through unchanged after placeholder substitution. */
    public static final InstructionArgumentType<String> STRING = new InstructionArgumentType<>(String.class, Function.identity());
    /** A signed 32-bit decimal integer. */
    public static final InstructionArgumentType<Integer> INTEGER = new InstructionArgumentType<>(Integer.class, Integer::parseInt);
    /** A finite double-precision number. */
    public static final InstructionArgumentType<Double> DOUBLE = new InstructionArgumentType<>(Double.class, value -> {
        double number = Double.parseDouble(value);
        if (!Double.isFinite(number)) throw new NumberFormatException(value);
        return number;
    });
    /** A finite single-precision number. */
    public static final InstructionArgumentType<Float> FLOAT = new InstructionArgumentType<>(Float.class, value -> {
        float number = Float.parseFloat(value);
        if (!Float.isFinite(number)) throw new NumberFormatException(value);
        return number;
    });

    /**
     * {@return a required argument with placeholders enabled}
     * @param key argument name
     */
    public InstructionArgument<T> required(String key) {
        return new InstructionArgument<>(key, type, parser, true);
    }

    /**
     * {@return an optional argument with placeholders enabled}
     * @param key argument name
     */
    public InstructionArgument<T> optional(String key) {
        return new InstructionArgument<>(key, type, parser, false);
    }
}
