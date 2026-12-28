package me.truec0der.trueportals.api.instruction.argument;

import java.util.function.Function;

public record InstructionArgument<T>(String key, Class<T> type, Function<String, T> parser, boolean required) {
    public T parse(String value) {
        return parser.apply(value);
    }
}
