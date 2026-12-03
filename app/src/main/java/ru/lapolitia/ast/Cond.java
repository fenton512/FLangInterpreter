package ru.lapolitia.ast;

import java.util.Optional;
import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record Cond(
        Expression condition,
        Expression consequent,
        Optional<Expression> alternative,
        SourcePosition position)
        implements Expression {
    public Cond(Expression condition, Expression consequent, Optional<Expression> alternative) {
        this(condition, consequent, alternative, null);
    }

    @Override
    public void accept(AstVisitor visitor) {
        visitor.visitCond(this);
    }

    @Override
    public Expression accept(AstTransformer transformer) {
        return transformer.transformCond(this);
    }
}
