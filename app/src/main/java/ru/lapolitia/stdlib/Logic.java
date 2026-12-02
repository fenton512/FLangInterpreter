package ru.lapolitia.stdlib;

import ru.lapolitia.interpreter.value.Value;
import ru.lapolitia.interpreter.value.Values;

/** Implementations of the logical standard functions: and, or, xor, not. */
final class Logic {
    private Logic() {}

    static Value and(Value left, Value right) {
        return Values.bool(Values.asBool(left, "and") && Values.asBool(right, "and"));
    }

    static Value or(Value left, Value right) {
        return Values.bool(Values.asBool(left, "or") || Values.asBool(right, "or"));
    }

    static Value xor(Value left, Value right) {
        return Values.bool(Values.asBool(left, "xor") ^ Values.asBool(right, "xor"));
    }

    static Value not(Value value) {
        return Values.bool(!Values.asBool(value, "not"));
    }
}
