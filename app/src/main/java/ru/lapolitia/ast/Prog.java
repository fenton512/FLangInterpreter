package ru.lapolitia.ast;

import java.util.List;
import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.semantic.AstTransformer;
import ru.lapolitia.semantic.AstVisitor;

public record Prog(List<LocalBinding> locals, ListExpr body, SourcePosition position)
        implements Expression {
    public Prog {
        locals = List.copyOf(locals);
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
