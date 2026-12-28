package me.truec0der.trueportals.instruction;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionRegistry;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class InstructionParser {
    private static final Pattern ARGUMENT = Pattern.compile(
            "\\p{javaWhitespace}*+([^\\p{javaWhitespace}:]++):"
                    + "(?:\"((?:[^\"\\\\]++|\\\\.)*+)\"|(\\P{javaWhitespace}++))?",
            Pattern.DOTALL
    );
    private static final Pattern ESCAPE = Pattern.compile("\\\\([\"\\\\])");

    private final InstructionRegistry instructionRegistry;

    public Instruction parse(String line) {
        try {
            return parseOrThrow(line);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public Instruction parseOrThrow(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Instruction is empty");
        }

        line = line.stripTrailing();

        String actionKey = line.stripLeading()
                .split("\\p{javaWhitespace}++", 2)[0];

        InstructionAction action = instructionRegistry.getAction(actionKey);

        if (action == null) {
            throw new IllegalArgumentException("Unknown instruction '" + actionKey + "'");
        }

        int start = line.indexOf(actionKey) + actionKey.length();

        return new Instruction(action, parseArguments(action, line, start));
    }

    private Map<String, Object> parseArguments(
            InstructionAction action, String line, int start
    ) {
        Map<String, Object> values = new HashMap<>();
        Matcher matcher = ARGUMENT.matcher(line);

        while (start < line.length()) {
            if (!matcher.region(start, line.length()).lookingAt()) {
                throw error(start, "Expected an argument in key:value format");
            }

            String key = matcher.group(1);
            int position = matcher.end(1) + 1;

            var argument = action.getArgument(key);
            if (argument == null) throw error(position, "Unknown argument '" + key + "'");
            if (values.containsKey(key)) throw error(position, "Duplicate argument '" + key + "'");

            String value = readValue(matcher, line, key);

            try {
                values.put(key, argument.parse(value));
            } catch (NumberFormatException e) {
                String type = argument.type().getSimpleName().toUpperCase(Locale.ROOT);
                throw error(matcher.end(), "Invalid " + type + " value for argument '" + key + "': " + value);
            } catch (IllegalArgumentException e) {
                throw error(position, "Invalid value for argument '" + key + "': " + e.getMessage());
            }

            start = matcher.end();
        }

        for (var argument : action.getRequiredArguments()) {
            if (!values.containsKey(argument.key())) {
                throw error(line.length(),
                        "Missing required argument '" + argument.key() + "'");
            }
        }

        return values;
    }

    private String readValue(Matcher matcher, String line, String key) {
        String quoted = matcher.group(2);
        String bare = matcher.group(3);
        int position = matcher.end(1) + 1;

        if (quoted != null) {
            if (matcher.end() < line.length()
                    && !Character.isWhitespace(line.charAt(matcher.end()))) {
                throw error(matcher.end(), "Expected whitespace after argument '" + key + "'");
            }

            return ESCAPE.matcher(quoted).replaceAll("$1");
        }

        if (bare == null) throw error(position, "Missing value for argument '" + key + "'");
        if (bare.startsWith("\"")) throw error(position, "Unclosed quote in argument '" + key + "'");
        if (bare.contains("\"")) throw error(position, "Unexpected quote in argument '" + key + "'");

        return bare;
    }

    private IllegalArgumentException error(int position, String message) {
        return new IllegalArgumentException(
                message + " (column " + (position + 1) + ")"
        );
    }
}
