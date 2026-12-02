package ru.lapolitia.ast;

import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record Lambda(ListExpr parameters, Expression body, SourcePosition position)
        implements Expression {
    public Lambda(ListExpr parameters, Expression body) {
        this(parameters, body, null);
    }

    @Override
    public void accept(AstVisitor visitor) {
        visitor.visitLambda(this);
    }

    @Override
    public Expression accept(AstTransformer transformer) {
        return transformer.transformLambda(this);
    }
}
