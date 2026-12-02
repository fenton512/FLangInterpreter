package ru.lapolitia.ast;

import java.util.List;
import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record ListExpr(List<Expression> elements, SourcePosition position) implements Expression {
    public ListExpr(List<Expression> elements) {
        this(elements, null);
    }

    public ListExpr {
        elements = List.copyOf(elements);
    }

    @Override
    public void accept(AstVisitor visitor) {
        visitor.visitListExpr(this);
    }

    @Override
    public Expression accept(AstTransformer transformer) {
        return transformer.transformListExpr(this);
    }
}
