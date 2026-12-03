package ru.lapolitia.interpreter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import ru.lapolitia.ast.AstShapes;
import ru.lapolitia.ast.BooleanLiteral;
import ru.lapolitia.ast.Break;
import ru.lapolitia.ast.Cond;
import ru.lapolitia.ast.Expression;
import ru.lapolitia.ast.Func;
import ru.lapolitia.ast.Identifier;
import ru.lapolitia.ast.Lambda;
import ru.lapolitia.ast.ListExpr;
import ru.lapolitia.ast.LocalBinding;
import ru.lapolitia.ast.NullLiteral;
import ru.lapolitia.ast.NumberLiteral;
import ru.lapolitia.ast.Prog;
import ru.lapolitia.ast.Program;
import ru.lapolitia.ast.QuoteExpr;
import ru.lapolitia.ast.Return;
import ru.lapolitia.ast.SetQ;
import ru.lapolitia.ast.While;
import ru.lapolitia.interpreter.value.BoolValue;
import ru.lapolitia.interpreter.value.BuiltinValue;
import ru.lapolitia.interpreter.value.Callable;
import ru.lapolitia.interpreter.value.ClosureValue;
import ru.lapolitia.interpreter.value.CodeValue;
import ru.lapolitia.interpreter.value.IntValue;
import ru.lapolitia.interpreter.value.ListValue;
import ru.lapolitia.interpreter.value.NullValue;
import ru.lapolitia.interpreter.value.RealValue;
import ru.lapolitia.interpreter.value.SymbolValue;
import ru.lapolitia.interpreter.value.Value;
import ru.lapolitia.interpreter.value.Values;
import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.stdlib.StandardLibrary;

/**
 * Tree-walking evaluator for the FLang AST.
 *
 * <p>Calls in tail position are driven by a trampoline loop in {@link #apply}: instead of
 * recursing into the callee, the evaluator returns a deferred {@link TailCall} that the loop
 * picks up, so arbitrarily deep tail recursion runs in constant Java stack space.
 */
public final class Interpreter {
    private final Environment global;

    public Interpreter() {
        global = new Environment(null);
        StandardLibrary.link(global, this::evaluateData);
    }

    public Environment globalEnvironment() {
        return global;
    }

    private final class BreakSignal extends RuntimeException {
        private final SourcePosition position;

        private BreakSignal(SourcePosition position) {
            super(null, null, false, false);
            this.position = position;
        }
    }

    private final class ReturnSignal extends RuntimeException {
        private final Result result;
        private final SourcePosition position;

        private ReturnSignal(Result result, SourcePosition position) {
            super(null, null, false, false);
            this.result = result;
            this.position = position;
        }
    }

    /**
     * Result of evaluating an expression in a tail position: either a concrete value or a
     * deferred call that the trampoline in {@link #apply} drives in a loop.
     */
    private sealed interface Result permits Done, TailCall {}

    private record Done(Value value) implements Result {}

    private record TailCall(
            Callable callable, List<Value> arguments, Environment caller, List<Pending> pendings)
            implements Result {}

    /**
     * Work that must be applied to the value a deferred tail call eventually yields: the values
     * of a sequence evaluated before the call (which wrap the result in a list), and whether the
     * result is discarded (a prog always yields null on fall-through).
     */
    private record Pending(List<Value> prefix, boolean discard) {
        private Pending {
            prefix = List.copyOf(prefix);
        }
    }

    /** Evaluates every top-level expression and returns their values in order. */
    public List<Value> evaluateAll(Program program) {
        List<Value> values = new ArrayList<>(program.expressions().size());
        for (Expression expression : program.expressions()) {
            try {
                values.add(eval(expression, global));
            } catch (ReturnSignal signal) {
                throw new RuntimeError("return used outside a function", signal.position);
            } catch (BreakSignal signal) {
                throw new RuntimeError("break used outside a while loop", signal.position);
            }
        }
        return List.copyOf(values);
    }

    /** Evaluates the program and returns the value of its last expression. */
    public Value evaluate(Program program) {
        List<Value> values = evaluateAll(program);
        return values.isEmpty() ? Values.NULL : values.get(values.size() - 1);
    }

    /**
     * Evaluates an expression to a concrete value. Used for every context that must force the
     * result (arguments, conditions, and so on): deferred tail calls are driven to completion.
     */
    private Value eval(Expression expression, Environment environment) {
        try {
            return force(evalResult(expression, environment, false));
        } catch (RuntimeError error) {
            // Attach the position of the innermost evaluated expression with a known source
            // position, unless a more precise position has already been attached.
            if (error.position() == null && expression.position() != null) {
                throw new RuntimeError(error.getMessage(), expression.position());
            }
            throw error;
        }
    }

    /** Like {@link #eval}, but for tail positions: the result may be a deferred {@link TailCall}. */
    private Result evalTail(Expression expression, Environment environment) {
        try {
            return evalResult(expression, environment, true);
        } catch (RuntimeError error) {
            if (error.position() == null && expression.position() != null) {
                throw new RuntimeError(error.getMessage(), expression.position());
            }
            throw error;
        }
    }

    private Result evalAt(Expression expression, Environment environment, boolean tail) {
        return tail ? evalTail(expression, environment) : new Done(eval(expression, environment));
    }

    /** Drives deferred tail calls to a concrete value. */
    private Value force(Result result) {
        Deque<Pending> stack = new ArrayDeque<>();
        while (result instanceof TailCall call) {
            stack = pushPendings(call.pendings(), stack);
            result = new Done(apply(call.callable(), call.arguments(), call.caller()));
        }
        return wrap(((Done) result).value(), stack);
    }

    /** Pushes pendings so that the innermost one ends up on top of the stack. */
    private static Deque<Pending> pushPendings(List<Pending> pendings, Deque<Pending> stack) {
        for (Pending pending : pendings) {
            stack.push(pending);
        }
        return stack;
    }

    /** Adds {@code first} in front of {@code rest}, keeping the outermost pending first. */
    private static List<Pending> prepend(Pending first, List<Pending> rest) {
        List<Pending> result = new ArrayList<>(rest.size() + 1);
        result.add(first);
        result.addAll(rest);
        return result;
    }

    /** Applies pending sequence wrappers and discards to a value, innermost first. */
    private static Value wrap(Value value, Deque<Pending> stack) {
        while (!stack.isEmpty()) {
            Pending pending = stack.pop();
            if (!pending.prefix().isEmpty()) {
                List<Value> prefix = new ArrayList<>(pending.prefix());
                prefix.add(value);
                value = Values.list(prefix);
            }
            if (pending.discard()) {
                value = Values.NULL;
            }
        }
        return value;
    }

    private Result evalResult(Expression expression, Environment environment, boolean tail) {
        return switch (expression) {
            case NumberLiteral number ->
                    new Done(
                            number.isInt()
                                    ? new IntValue((long) number.value())
                                    : new RealValue(number.value()));
            case BooleanLiteral bool -> new Done(Values.bool(bool.value()));
            case NullLiteral nullLiteral -> new Done(Values.NULL);
            case Identifier identifier -> new Done(environment.lookup(identifier.name()));
            case QuoteExpr quote -> new Done(quote(quote.expression()));
            case SetQ setQ -> {
                Value value = eval(setQ.value(), environment);
                environment.set(setQ.name().name(), value);
                yield new Done(value);
            }
            case Func func -> {
                ClosureValue closure =
                        new ClosureValue(
                                AstShapes.parameterNames(func.parameters()),
                                func.body(),
                                environment);
                environment.define(func.name().name(), closure);
                yield new Done(closure);
            }
            case Lambda lambda ->
                    new Done(
                            new ClosureValue(
                                    AstShapes.parameterNames(lambda.parameters()),
                                    lambda.body(),
                                    environment));
            case Prog prog -> evalProg(prog, environment, tail);
            case Cond cond -> evalCond(cond, environment, tail);
            case While whileForm -> new Done(evalWhile(whileForm, environment));
            case Return returnForm ->
                    throw new ReturnSignal(
                            evalTail(returnForm.value(), environment), returnForm.position());
            case Break breakForm -> throw new BreakSignal(breakForm.position());
            case ListExpr list -> evalList(list, environment, tail);
            case Program program -> evalProgram(program, environment, tail);
        };
    }

    private Result evalProgram(Program program, Environment environment, boolean tail) {
        List<Expression> expressions = program.expressions();
        if (expressions.isEmpty()) {
            return new Done(Values.NULL);
        }
        for (int index = 0; index < expressions.size() - 1; index++) {
            eval(expressions.get(index), environment);
        }
        return evalAt(expressions.get(expressions.size() - 1), environment, tail);
    }

    private Result evalList(ListExpr list, Environment environment, boolean tail) {
        List<Expression> elements = list.elements();
        if (AstShapes.isApplication(list)) {
            Value head = eval(elements.get(0), environment);
            if (!(head instanceof Callable callable)) {
                List<Value> values = new ArrayList<>(elements.size());
                values.add(head);
                for (int index = 1; index < elements.size(); index++) {
                    values.add(eval(elements.get(index), environment));
                }
                return new Done(Values.list(values));
                // throw new RuntimeError(
                //         "attempted to call a non-callable value of type " + Values.typeName(head));
            }
            List<Value> arguments = new ArrayList<>(elements.size() - 1);
            for (int index = 1; index < elements.size(); index++) {
                arguments.add(eval(elements.get(index), environment));
            }
            if (tail && isDeferrable(callable)) {
                return new TailCall(callable, arguments, environment, List.of());
            }
            return new Done(apply(callable, arguments, environment));
        }

        if (elements.isEmpty()) {
            return new Done(Values.NULL);
        }
        List<Value> values = new ArrayList<>(elements.size());
        for (int index = 0; index < elements.size() - 1; index++) {
            values.add(eval(elements.get(index), environment));
        }
        Result lastResult = evalAt(elements.get(elements.size() - 1), environment, tail);
        if (lastResult instanceof TailCall call) {
            // The sequence value is the call's eventual value wrapped in the list of the
            // values evaluated before it.
            return new TailCall(
                    call.callable(),
                    call.arguments(),
                    call.caller(),
                    prepend(new Pending(values, false), call.pendings()));
        }
        values.add(((Done) lastResult).value());
        return new Done(Values.list(values));
    }

    /**
     * A call in tail position is deferred when it may re-enter the evaluator: closures and the
     * eval builtin. Every other builtin is a leaf operation.
     */
    private static boolean isDeferrable(Callable callable) {
        return callable instanceof ClosureValue
                || (callable instanceof BuiltinValue builtin && builtin.name().equals("eval"));
    }

    /**
     * Applies a callable to its arguments. Tail calls are resolved in a loop: a deferred call
     * replaces the current one instead of recursing, which keeps the Java stack constant.
     */
    private Value apply(Callable callable, List<Value> arguments, Environment caller) {
        Deque<Pending> stack = new ArrayDeque<>();
        while (true) {
            if (callable instanceof BuiltinValue builtin) {
                if (arguments.size() != builtin.arity()) {
                    throw new RuntimeError(
                            builtin.name()
                                    + ": expected "
                                    + builtin.arity()
                                    + " argument(s), got "
                                    + arguments.size());
                }
                if (builtin.name().equals("eval")) {
                    Result dataResult = evaluateDataResult(arguments.get(0), caller);
                    if (dataResult instanceof TailCall next) {
                        stack = pushPendings(next.pendings(), stack);
                        callable = next.callable();
                        arguments = next.arguments();
                        caller = next.caller();
                        continue;
                    }
                    return wrap(((Done) dataResult).value(), stack);
                }
                return wrap(builtin.invoke(arguments, caller), stack);
            }

            ClosureValue closure = (ClosureValue) callable;
            if (arguments.size() != closure.parameters().size()) {
                throw new RuntimeError(
                        "closure: expected "
                                + closure.parameters().size()
                                + " argument(s), got "
                                + arguments.size());
            }
            Environment frame = new Environment(closure.environment());
            for (int index = 0; index < arguments.size(); index++) {
                frame.define(closure.parameters().get(index), arguments.get(index));
            }

            Result result;
            try {
                result = evalTail(closure.body(), frame);
            } catch (ReturnSignal signal) {
                if (signal.result instanceof TailCall next) {
                    stack = pushPendings(next.pendings(), stack);
                    callable = next.callable();
                    arguments = next.arguments();
                    caller = next.caller();
                    continue;
                }
                return wrap(((Done) signal.result).value(), stack);
            }
            if (result instanceof TailCall next) {
                stack = pushPendings(next.pendings(), stack);
                callable = next.callable();
                arguments = next.arguments();
                caller = next.caller();
                continue;
            }
            return wrap(((Done) result).value(), stack);
        }
    }

    private Result evalProg(Prog prog, Environment environment, boolean tail) {
        Environment frame = Environment.progFrame(environment);

        // Initializers are evaluated in the enclosing scope before the locals are bound
        // (LET-like, left to right); a bare name defaults to null.
        for (LocalBinding local : prog.locals()) {
            Value initial = local.init().map(init -> eval(init, environment)).orElse(Values.NULL);
            frame.define(local.name().name(), initial);
        }

        List<Expression> body = prog.body().elements();
        try {
            for (int index = 0; index < body.size() - 1; index++) {
                eval(body.get(index), frame);
            }
            if (!body.isEmpty()) {
                Result last = evalAt(body.get(body.size() - 1), frame, tail);
                if (last instanceof TailCall call) {
                    // A prog yields null on fall-through, so the deferred call's result is
                    // discarded while the call itself still runs in tail position.
                    return new TailCall(
                            call.callable(),
                            call.arguments(),
                            call.caller(),
                            prepend(new Pending(List.of(), true), call.pendings()));
                }
            }
        } catch (ReturnSignal signal) {
            return signal.result;
        }
        // Like LISP prog, running off the end of the body returns null.
        return new Done(Values.NULL);
    }

    private Result evalCond(Cond cond, Environment environment, boolean tail) {
        boolean condition = Values.asBool(eval(cond.condition(), environment), "cond");
        if (condition) {
            return evalAt(cond.consequent(), environment, tail);
        }
        return cond.alternative()
                .map(alternative -> evalAt(alternative, environment, tail))
                .orElse(new Done(Values.NULL));
    }

    private Value evalWhile(While whileForm, Environment environment) {
        while (Values.asBool(eval(whileForm.condition(), environment), "while")) {
            try {
                eval(whileForm.body(), environment);
            } catch (BreakSignal signal) {
                break;
            }
        }
        return Values.NULL;
    }

    private Value quote(Expression expression) {
        return switch (expression) {
            case Identifier identifier -> new SymbolValue(identifier.name());
            case NumberLiteral number -> Values.number(number.value(), number.isInt());
            case BooleanLiteral bool -> Values.bool(bool.value());
            case NullLiteral nullLiteral -> Values.NULL;
            case ListExpr list -> Values.list(list.elements().stream().map(this::quote).toList());
            case Program program -> new CodeValue(program);
            case QuoteExpr quote -> new CodeValue(quote);
            case SetQ setQ -> new CodeValue(setQ);
            case Func func -> new CodeValue(func);
            case Lambda lambda -> new CodeValue(lambda);
            case Prog prog -> new CodeValue(prog);
            case Cond cond -> new CodeValue(cond);
            case While whileForm -> new CodeValue(whileForm);
            case Return returnForm -> new CodeValue(returnForm);
            case Break breakForm -> new CodeValue(breakForm);
        };
    }

    private Value evaluateData(Value value, Environment environment) {
        return force(evaluateDataResult(value, environment));
    }

    private Result evaluateDataResult(Value value, Environment environment) {
        if (value instanceof CodeValue code) {
            return evalTail(code.expression(), environment);
        }
        if (value instanceof SymbolValue symbol) {
            return new Done(environment.lookup(symbol.name()));
        }
        if (value instanceof ListValue list) {
            return evalTail(toExpression(list), environment);
        }
        return new Done(value);
    }

    private Expression toExpression(Value value) {
        if (value instanceof IntValue integer) {
            return new NumberLiteral(integer.value(), true);
        }
        if (value instanceof RealValue real) {
            return new NumberLiteral(real.value(), false);
        }
        if (value instanceof BoolValue bool) {
            return new BooleanLiteral(bool.value());
        }
        if (value instanceof NullValue) {
            return new NullLiteral();
        }
        if (value instanceof SymbolValue symbol) {
            return new Identifier(symbol.name());
        }
        if (value instanceof CodeValue code) {
            return code.expression();
        }
        if (value instanceof ListValue list) {
            return new ListExpr(list.elements().stream().map(this::toExpression).toList());
        }
        throw new RuntimeError("cannot evaluate " + Values.typeName(value) + " as code");
    }
}
