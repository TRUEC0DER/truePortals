package me.truec0der.trueportals.api.instruction.argument;

import java.util.function.Function;
import java.util.regex.Pattern;

public record InstructionArgument<T>(String key, Class<T> type, Function<String, T> parser,
                                     boolean required, boolean placeholders) {
    private static final Pattern PLACEHOLDER = Pattern.compile("%[^%]+%");

    public InstructionArgument(String key, Class<T> type, Function<String, T> parser, boolean required) {
        this(key, type, parser, required, true);
    }

    public boolean hasPlaceholders(String value) {
        return placeholders && value.indexOf('%') >= 0 && PLACEHOLDER.matcher(value).find();
    }

    public InstructionArgument<T> placeholders(boolean enabled) {
        return new InstructionArgument<>(key, type, parser, required, enabled);
    }

    public T parse(String value) {
        return parser.apply(value);
    }
}
