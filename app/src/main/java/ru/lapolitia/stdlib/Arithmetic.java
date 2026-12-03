package ru.lapolitia.stdlib;

import ru.lapolitia.interpreter.RuntimeError;
import ru.lapolitia.interpreter.value.IntValue;
import ru.lapolitia.interpreter.value.RealValue;
import ru.lapolitia.interpreter.value.Value;
import ru.lapolitia.interpreter.value.Values;

/** Implementations of the arithmetic standard functions: plus, minus, times, divide. */
final class Arithmetic {
    private Arithmetic() {}

    enum Operation {
        PLUS,
        MINUS,
        TIMES,
        DIVIDE
    }

    static Value apply(Operation operation, Value left, Value right) {
        String name = name(operation);
        if (left instanceof IntValue leftInt && right instanceof IntValue rightInt) {
            long leftValue = leftInt.value();
            long rightValue = rightInt.value();
            checkDivisor(operation, rightValue);
            long result =
                    switch (operation) {
                        case PLUS -> leftValue + rightValue;
                        case MINUS -> leftValue - rightValue;
                        case TIMES -> leftValue * rightValue;
                        case DIVIDE -> leftValue / rightValue;
                    };
            return new IntValue(result);
        }

        double leftValue = Values.asNumber(left, name);
        double rightValue = Values.asNumber(right, name);
        checkDivisor(operation, rightValue);
        double result =
                switch (operation) {
                    case PLUS -> leftValue + rightValue;
                    case MINUS -> leftValue - rightValue;
                    case TIMES -> leftValue * rightValue;
                    case DIVIDE -> leftValue / rightValue;
                };
        return new RealValue(result);
    }

    private static void checkDivisor(Operation operation, double divisor) {
        if (operation == Operation.DIVIDE && divisor == 0.0) {
            throw new RuntimeError("divide: division by zero");
        }
    }

    private static String name(Operation operation) {
        return switch (operation) {
            case PLUS -> "plus";
            case MINUS -> "minus";
            case TIMES -> "times";
            case DIVIDE -> "divide";
        };
    }
}
