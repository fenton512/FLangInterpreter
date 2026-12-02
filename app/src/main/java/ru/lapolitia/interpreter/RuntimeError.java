package ru.lapolitia.interpreter;

import ru.lapolitia.lexer.SourcePosition;

public final class RuntimeError extends RuntimeException {
    private final SourcePosition position;

    public RuntimeError(String message) {
        this(message, null);
    }

    public RuntimeError(String message, SourcePosition position) {
        super(message);
        this.position = position;
    }

    /** Source position of the error-bearing expression, or {@code null} when unknown. */
    public SourcePosition position() {
        return position;
    }
}
