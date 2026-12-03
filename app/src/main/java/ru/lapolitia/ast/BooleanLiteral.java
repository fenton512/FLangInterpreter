package ru.lapolitia.ast;

import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record BooleanLiteral(boolean value, SourcePosition position) implements Expression {
    public BooleanLiteral(boolean value) {
        this(value, null);
    }

    @Override
    public void accept(AstVisitor visitor) {
        visitor.visitBooleanLiteral(this);
    }

    @Override
    public Expression accept(AstTransformer transformer) {
        return transformer.transformBooleanLiteral(this);
    }
}
