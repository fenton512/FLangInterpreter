package ru.lapolitia.ast;

import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record Prog(ListExpr locals, ListExpr body, SourcePosition position) implements Expression {
    public Prog(ListExpr locals, ListExpr body) {
        this(locals, body, null);
    }

    @Override
    public void accept(AstVisitor visitor) {
        visitor.visitProg(this);
    }

    @Override
    public Expression accept(AstTransformer transformer) {
        return transformer.transformProg(this);
    }
}
