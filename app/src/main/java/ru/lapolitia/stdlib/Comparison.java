package ru.lapolitia.stdlib;

import java.util.List;
import ru.lapolitia.interpreter.RuntimeError;
import ru.lapolitia.interpreter.value.BoolValue;
import ru.lapolitia.interpreter.value.Callable;
import ru.lapolitia.interpreter.value.IntValue;
import ru.lapolitia.interpreter.value.ListValue;
import ru.lapolitia.interpreter.value.RealValue;
import ru.lapolitia.interpreter.value.Value;
import ru.lapolitia.interpreter.value.Values;

/** Implementations of the comparison standard functions: equal, nonequal, less, lesseq,
 * greater, greatereq. */
final class Comparison {
    private Comparison() {}

    static boolean equal(Value left, Value right) {
        if (left == right) {
            return true;
        }
        if (left instanceof IntValue leftInt) {
            if (right instanceof IntValue rightInt) {
                return leftInt.value() == rightInt.value();
            }
            if (right instanceof RealValue rightReal) {
                return leftInt.value() == rightReal.value();
            }
            return false;
        }
        if (left instanceof RealValue leftReal) {
            if (right instanceof IntValue rightInt) {
                return leftReal.value() == rightInt.value();
            }
            if (right instanceof RealValue rightReal) {
                return leftReal.value() == rightReal.value();
            }
            return false;
        }
        if (left instanceof ListValue leftList && right instanceof ListValue rightList) {
            List<Value> leftElements = leftList.elements();
            List<Value> rightElements = rightList.elements();
            if (leftElements.size() != rightElements.size()) {
                return false;
            }
            for (int index = 0; index < leftElements.size(); index++) {
                if (!equal(leftElements.get(index), rightElements.get(index))) {
                    return false;
                }
            }
            return true;
        }
        if (left instanceof Callable || right instanceof Callable) {
            return false;
        }
        return left.equals(right);
    }

    static int compare(Value left, Value right, String operation) {
        if (left instanceof IntValue leftInt && right instanceof IntValue rightInt) {
            return Long.compare(leftInt.value(), rightInt.value());
        }
        if (left instanceof BoolValue leftBool && right instanceof BoolValue rightBool) {
            return Boolean.compare(leftBool.value(), rightBool.value());
        }
        if (Values.isNumber(left) && Values.isNumber(right)) {
            return Double.compare(
                    Values.asNumber(left, operation), Values.asNumber(right, operation));
        }
        throw new RuntimeError(
                operation
                        + ": expected two numbers, got "
                        + Values.typeName(left)
                        + " and "
                        + Values.typeName(right));
    }
}
