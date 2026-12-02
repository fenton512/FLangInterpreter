package ru.lapolitia.interpreter.value;

import java.util.List;
import ru.lapolitia.interpreter.RuntimeError;

/** Factories and coercion helpers shared by the interpreter and the standard library. */
public final class Values {
    public static final NullValue NULL = NullValue.INSTANCE;
    public static final BoolValue TRUE = new BoolValue(true);
    public static final BoolValue FALSE = new BoolValue(false);

    private Values() {}

    public static BoolValue bool(boolean value) {
        return value ? TRUE : FALSE;
    }

    public static Value number(double value, boolean isInt) {
        return isInt ? new IntValue((long) value) : new RealValue(value);
    }

    public static Value list(List<Value> elements) {
        return elements.isEmpty() ? NULL : new ListValue(elements);
    }

    public static boolean isNumber(Value value) {
        return value instanceof IntValue || value instanceof RealValue;
    }

    public static double asNumber(Value value, String operation) {
        if (value instanceof IntValue integer) {
            return integer.value();
        }
        if (value instanceof RealValue real) {
            return real.value();
        }
        throw new RuntimeError(operation + ": expected a number, got " + typeName(value));
    }

    public static boolean asBool(Value value, String operation) {
        if (value instanceof BoolValue bool) {
            return bool.value();
        }
        throw new RuntimeError(operation + ": expected a bool, got " + typeName(value));
    }

    public static String typeName(Value value) {
        if (value instanceof IntValue) {
            return "int";
        }
        if (value instanceof RealValue) {
            return "real";
        }
        if (value instanceof BoolValue) {
            return "bool";
        }
        if (value instanceof NullValue) {
            return "null";
        }
        if (value instanceof ListValue) {
            return "list";
        }
        if (value instanceof SymbolValue) {
            return "symbol";
        }
        if (value instanceof ClosureValue) {
            return "closure";
        }
        if (value instanceof BuiltinValue) {
            return "builtin";
        }
        if (value instanceof CodeValue) {
            return "code";
        }
        throw new IllegalArgumentException("unknown value: " + value);
    }
}
