package me.truec0der.trueportals.api.instruction.argument;

import java.util.function.Function;

public record InstructionArgumentType<T>(Class<T> type, Function<String, T> parser) {
    public static final InstructionArgumentType<String> STRING = new InstructionArgumentType<>(String.class, Function.identity());
    public static final InstructionArgumentType<Integer> INTEGER = new InstructionArgumentType<>(Integer.class, Integer::parseInt);
    public static final InstructionArgumentType<Double> DOUBLE = new InstructionArgumentType<>(Double.class, value -> {
        double number = Double.parseDouble(value);
        if (!Double.isFinite(number)) throw new NumberFormatException(value);
        return number;
    });
    public static final InstructionArgumentType<Float> FLOAT = new InstructionArgumentType<>(Float.class, value -> {
        float number = Float.parseFloat(value);
        if (!Float.isFinite(number)) throw new NumberFormatException(value);
        return number;
    });

    public InstructionArgument<T> required(String key) {
        return new InstructionArgument<>(key, type, parser, true);
    }

    public InstructionArgument<T> optional(String key) {
        return new InstructionArgument<>(key, type, parser, false);
    }
}
