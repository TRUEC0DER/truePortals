package me.truec0der.trueportals.api.instruction.argument;

import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * A named argument accepted by an instruction action.
 * @param <T> parsed value type
 * @param key argument name in presets
 * @param type runtime value class
 * @param parser converts text to a typed value
 * @param required whether the caller must supply a value
 * @param placeholders whether to expand placeholders before parsing
 */
public record InstructionArgument<T>(String key, Class<T> type, Function<String, T> parser,
                                     boolean required, boolean placeholders) {
    private static final Pattern PLACEHOLDER = Pattern.compile("%[^%]+%");

    /**
     * Creates an argument with placeholders enabled.
     * @param key argument name
     * @param type runtime value class
     * @param parser converts text to a typed value
     * @param required whether a value is mandatory
     */
    public InstructionArgument(String key, Class<T> type, Function<String, T> parser, boolean required) {
        this(key, type, parser, required, true);
    }

    /**
     * {@return whether the value needs runtime substitution for this argument}
     * @param value text to inspect
     */
    public boolean hasPlaceholders(String value) {
        return placeholders && value.indexOf('%') >= 0 && PLACEHOLDER.matcher(value).find();
    }

    /**
     * {@return a copy with the requested placeholder setting}
     * @param enabled false to parse the input literally
     */
    public InstructionArgument<T> placeholders(boolean enabled) {
        return new InstructionArgument<>(key, type, parser, required, enabled);
    }

    /**
     * {@return the typed value produced by the parser}
     * @param value text after any placeholder substitution
     */
    public T parse(String value) {
        return parser.apply(value);
    }
}
