package ru.lapolitia.stdlib;

import java.util.ArrayList;
import java.util.List;
import ru.lapolitia.interpreter.RuntimeError;
import ru.lapolitia.interpreter.value.ListValue;
import ru.lapolitia.interpreter.value.NullValue;
import ru.lapolitia.interpreter.value.Value;
import ru.lapolitia.interpreter.value.Values;

/** Implementations of the list standard functions: head, first, tail, cons. */
final class ListOperations {
    private ListOperations() {}

    static Value head(Value value) {
        if (value instanceof ListValue list) {
            return list.elements().get(0);
        }
        throw new RuntimeError("head: expected a non-empty list, got " + Values.typeName(value));
    }

    static Value tail(Value value) {
        if (value instanceof ListValue list) {
            return Values.list(list.elements().subList(1, list.elements().size()));
        }
        throw new RuntimeError("tail: expected a non-empty list, got " + Values.typeName(value));
    }

    static Value cons(Value element, Value rest) {
        List<Value> elements = new ArrayList<>();
        elements.add(element);
        if (rest instanceof ListValue list) {
            elements.addAll(list.elements());
        } else if (!(rest instanceof NullValue)) {
            throw new RuntimeError(
                    "cons: expected a list as second argument, got " + Values.typeName(rest));
        }
        return new ListValue(elements);
    }
}
