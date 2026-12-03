package ru.lapolitia.ast;

import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record NullLiteral(SourcePosition position) implements Expression {
    public NullLiteral() {
        this(null);
    }

    @Override
    public void accept(AstVisitor visitor) {
        visitor.visitNullLiteral(this);
    }

    @Override
    public Expression accept(AstTransformer transformer) {
        return transformer.transformNullLiteral(this);
    }
}
