package ru.lapolitia.ast;

import java.util.Objects;
import java.util.Optional;
import ru.lapolitia.lexer.SourcePosition;

/**
 * A single local declaration in a {@link Prog}: a name and an optional initializer. When the
 * initializer is empty the variable is bound to {@code null}, like a bare name in LISP's prog.
 */
public record LocalBinding(Identifier name, Optional<Expression> init, SourcePosition position) {
    public LocalBinding {
        Objects.requireNonNull(name);
        Objects.requireNonNull(init);
    }
}
