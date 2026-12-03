package ru.lapolitia.ast;

import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record NumberLiteral(double value, boolean isInt, SourcePosition position)
        implements Expression {
    public NumberLiteral(double value, boolean isInt) {
        this(value, isInt, null);
    }

    @Override
    public void accept(AstVisitor visitor) {
        visitor.visitNumberLiteral(this);
    }

    @Override
    public Expression accept(AstTransformer transformer) {
        return transformer.transformNumberLiteral(this);
    }
}
