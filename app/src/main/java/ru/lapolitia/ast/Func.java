package ru.lapolitia.ast;

import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record Func(Identifier name, ListExpr parameters, Expression body, SourcePosition position)
        implements Expression {
    public Func(Identifier name, ListExpr parameters, Expression body) {
        this(name, parameters, body, null);
    }

    @Override
    public void accept(AstVisitor visitor) {
        visitor.visitFunc(this);
    }

    @Override
    public Expression accept(AstTransformer transformer) {
        return transformer.transformFunc(this);
    }
}
