package ru.lapolitia.stdlib;

import ru.lapolitia.interpreter.value.BoolValue;
import ru.lapolitia.interpreter.value.IntValue;
import ru.lapolitia.interpreter.value.ListValue;
import ru.lapolitia.interpreter.value.NullValue;
import ru.lapolitia.interpreter.value.RealValue;
import ru.lapolitia.interpreter.value.Value;

/** Implementations of the type predicate standard functions: isint, isreal, isbool, isnull,
 * isatom, islist. */
final class Predicates {
    private Predicates() {}

    static boolean isInt(Value value) {
        return value instanceof IntValue;
    }

    static boolean isReal(Value value) {
        return value instanceof RealValue;
    }

    static boolean isBool(Value value) {
        return value instanceof BoolValue;
    }

    static boolean isNull(Value value) {
        return value instanceof NullValue;
    }

    static boolean isAtom(Value value) {
        return !(value instanceof NullValue) && !(value instanceof ListValue);
    }

    static boolean isList(Value value) {
        return value instanceof ListValue;
    }
}
