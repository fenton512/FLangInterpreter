package ru.lapolitia.interpreter;

import java.util.HashMap;
import java.util.Map;
import ru.lapolitia.interpreter.value.Value;

/**
 * Lexically nested variable storage. Frames are mutable and closures capture them by reference,
 * which makes recursive local functions and escaping closures work.
 */
public final class Environment {
    private final Environment parent;
    private final Map<String, Value> values = new HashMap<>();

    /**
     * When true, {@link #set} mutates the nearest existing binding along the enclosing chain
     * instead of always creating a shadowing binding in this frame. Prog frames use this: setq
     * inside a prog updates the prog local when it is declared, and an outer binding otherwise.
     */
    private final boolean setMutatesOuterBindings;

    public Environment(Environment parent) {
        this(parent, false);
    }

    private Environment(Environment parent, boolean setMutatesOuterBindings) {
        this.parent = parent;
        this.setMutatesOuterBindings = setMutatesOuterBindings;
    }

    /** Creates a frame for a prog body; see {@link #set} for its assignment behavior. */
    public static Environment progFrame(Environment parent) {
        return new Environment(parent, true);
    }

    public Value lookup(String name) {
        for (Environment environment = this;
                environment != null;
                environment = environment.parent) {
            if (environment.values.containsKey(name)) {
                return environment.values.get(name);
            }
        }
        throw new RuntimeError("unknown identifier: " + name);
    }

    /** Defines or replaces a binding in this frame. */
    public void define(String name, Value value) {
        values.put(name, value);
    }

    /**
     * FLang's {@code setq} assigns a name in the current frame, creating it there when absent.
     * This shadows outer bindings instead of mutating them. Prog frames are the exception: there
     * {@code setq} mutates the nearest existing binding along the enclosing chain, so declared
     * prog locals are updated and outer variables are mutated unless shadowed by a local.
     */
    public void set(String name, Value value) {
        if (values.containsKey(name)) {
            values.put(name, value);
            return;
        }
        if (setMutatesOuterBindings) {
            for (Environment environment = parent;
                    environment != null;
                    environment = environment.parent) {
                if (environment.values.containsKey(name)) {
                    environment.values.put(name, value);
                    return;
                }
            }
        }
        define(name, value);
    }

    public boolean containsLocal(String name) {
        return values.containsKey(name);
    }

    public Environment parent() {
        return parent;
    }
}
