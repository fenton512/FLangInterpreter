package ru.lapolitia.semantic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ru.lapolitia.ast.AstShapes;
import ru.lapolitia.ast.Expression;
import ru.lapolitia.ast.Func;
import ru.lapolitia.ast.Identifier;
import ru.lapolitia.ast.Lambda;
import ru.lapolitia.ast.ListExpr;
import ru.lapolitia.ast.LocalBinding;
import ru.lapolitia.ast.Prog;
import ru.lapolitia.ast.Program;
import ru.lapolitia.ast.QuoteExpr;
import ru.lapolitia.ast.SetQ;
import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.stdlib.StandardLibrary;

public final class DeclarationVisitor extends AbstractAstVisitor {
    /** Special forms: syntax keywords that are never treated as ordinary identifiers. */
    private static final Set<String> SPECIAL_FORM_NAMES =
            Set.of("quote", "setq", "func", "lambda", "prog", "cond", "while", "return", "break");

    private static final Set<String> LITERAL_NAMES = Set.of("true", "false", "null");

    /**
     * Names predefined by the language: special forms, literals, and the standard functions
     * linked by {@link StandardLibrary}. None of them may be declared or assigned to, and using
     * them never requires a prior declaration.
     */
    private static final Set<String> BUILT_IN_NAMES = builtInNames();

    private static Set<String> builtInNames() {
        Set<String> names = new HashSet<>(SPECIAL_FORM_NAMES);
        names.addAll(LITERAL_NAMES);
        names.addAll(StandardLibrary.functionNames());
        return Set.copyOf(names);
    }

    private final List<SemanticError> errors = new ArrayList<>();
    private final Deque<Map<String, SymbolKind>> scopes = new ArrayDeque<>();
    private int progDepth;

    public List<SemanticError> analyze(Program program) {
        errors.clear();
        scopes.clear();
        scopes.push(new HashMap<>());
        program.accept(this);
        return List.copyOf(errors);
    }

    @Override
    public void visitIdentifier(Identifier expression) {
        if (find(expression.name()) == null && !isStandardFunction(expression.name())) {
            report("unknown identifier: " + expression.name(), expression.position());
        }
    }

    @Override
    public void visitListExpr(ListExpr expression) {
        List<Expression> elements = expression.elements();
        if (elements.isEmpty()) {
            return;
        }

        Expression head = elements.get(0);
        if (head instanceof Identifier identifier) {
            if (!BUILT_IN_NAMES.contains(identifier.name())) {
                requireDeclared(identifier.name(), identifier.position());
            }
            elements.subList(1, elements.size()).forEach(child -> child.accept(this));
            return;
        }

        elements.forEach(child -> child.accept(this));
    }

    @Override
    public void visitSetQ(SetQ expression) {
        String name = expression.name().name();
        SymbolKind current = currentScope().get(name);
        if (current == SymbolKind.FUNCTION || isBuiltIn(name)) {
            report("cannot assign to reserved name: " + name, expression.name().position());
        } else if (current == null) {
            // Inside a prog, setq mutates the nearest outer binding, so assigning to an outer
            // function would silently overwrite it; reject it like a same-scope assignment.
            if (progDepth > 0 && find(name) == SymbolKind.FUNCTION) {
                report("cannot assign to reserved name: " + name, expression.name().position());
            } else {
                currentScope().put(name, SymbolKind.VARIABLE);
            }
        }
        expression.value().accept(this);
    }

    @Override
    public void visitFunc(Func expression) {
        String name = expression.name().name();
        declare(name, SymbolKind.FUNCTION, expression.name().position());

        scopes.push(new HashMap<>());
        try {
            declareParameters(expression.parameters());
            visitFunctionBody(expression.body());
        } finally {
            scopes.pop();
        }
    }

    @Override
    public void visitLambda(Lambda expression) {
        scopes.push(new HashMap<>());
        try {
            declareParameters(expression.parameters());
            visitFunctionBody(expression.body());
        } finally {
            scopes.pop();
        }
    }

    @Override
    public void visitProg(Prog expression) {
        // Initializers are evaluated in the enclosing scope, before the locals are bound, so
        // they are checked against the outer scopes only.
        for (LocalBinding binding : expression.locals()) {
            binding.init().ifPresent(init -> init.accept(this));
        }

        scopes.push(new HashMap<>());
        progDepth++;
        try {
            for (LocalBinding binding : expression.locals()) {
                declare(binding.name().name(), SymbolKind.VARIABLE, binding.name().position());
            }
            expression.body().elements().forEach(child -> child.accept(this));
        } finally {
            progDepth--;
            scopes.pop();
        }
    }

    @Override
    public void visitQuoteExpr(QuoteExpr expression) {}

    private void visitFunctionBody(Expression body) {
        if (body instanceof ListExpr list && AstShapes.isSequence(list)) {
            list.elements().forEach(child -> child.accept(this));
        } else {
            body.accept(this);
        }
    }

    private void declareParameters(ListExpr parameters) {
        parameters
                .elements()
                .forEach(
                        parameter ->
                                declare(
                                        ((Identifier) parameter).name(),
                                        SymbolKind.VARIABLE,
                                        parameter.position()));
    }

    private void declare(String name, SymbolKind kind, SourcePosition position) {
        if (isBuiltIn(name)) {
            report("cannot declare reserved name: " + name, position);
        } else if (currentScope().containsKey(name)) {
            report("duplicate declaration: " + name, position);
        } else {
            currentScope().put(name, kind);
        }
    }

    private void requireDeclared(String name, SourcePosition position) {
        if (find(name) == null) {
            report("unknown identifier: " + name, position);
        }
    }

    private SymbolKind find(String name) {
        for (Map<String, SymbolKind> scope : scopes) {
            SymbolKind symbol = scope.get(name);
            if (symbol != null) {
                return symbol;
            }
        }
        return null;
    }

    private Map<String, SymbolKind> currentScope() {
        return scopes.peek();
    }

    private boolean isBuiltIn(String name) {
        return BUILT_IN_NAMES.contains(name);
    }

    /**
     * Standard functions are predefined bindings linked by the interpreter, so they can be
     * referenced as ordinary identifiers anywhere, for example passed as function arguments
     * without evaluation: {@code (foldl plus 0 lst)}.
     */
    private boolean isStandardFunction(String name) {
        return StandardLibrary.functionNames().contains(name);
    }

    private void report(String message, SourcePosition position) {
        errors.add(new SemanticError(message, position));
    }

    private enum SymbolKind {
        VARIABLE,
        FUNCTION
    }
}
