package ru.lapolitia.interpreter.value;

import java.util.List;
import ru.lapolitia.interpreter.Environment;

/** Callable behavior of a {@link BuiltinValue}. */
@FunctionalInterface
public interface BuiltinFunction {
    Value invoke(List<Value> arguments, Environment environment);
}
