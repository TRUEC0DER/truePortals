package me.truec0der.trueportals.instruction;

public enum InstructionArgumentType {
    STRING,
    INTEGER,
    DOUBLE,
    FLOAT;

    Object parse(String value) {
        return switch (this) {
            case STRING -> value;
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
