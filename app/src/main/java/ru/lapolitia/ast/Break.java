package ru.lapolitia.ast;

import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record Break(SourcePosition position) implements Expression {
    public Break() {
        this(null);
    }

    @Override
    public void accept(AstVisitor visitor) {
        visitor.visitBreak(this);
    }

    @Override
    public Expression accept(AstTransformer transformer) {
        return transformer.transformBreak(this);
    }
}
