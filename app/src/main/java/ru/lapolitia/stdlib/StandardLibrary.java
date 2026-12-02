package ru.lapolitia.stdlib;

import java.util.Set;
import ru.lapolitia.interpreter.Environment;
import ru.lapolitia.interpreter.value.BuiltinFunction;
import ru.lapolitia.interpreter.value.BuiltinValue;
import ru.lapolitia.interpreter.value.Value;
import ru.lapolitia.interpreter.value.Values;

/**
 * The FLang standard library.
 *
 * <p>Standard functions are ordinary identifiers during lexing, parsing and semantic analysis:
 * the language has no dedicated tokens for them. This module holds their implementations and
 * links them to the global environment at interpretation time, so a call such as {@code (plus 1
 * 2)} resolves the identifier {@code plus} to a {@link BuiltinValue} and invokes it.
 */
public final class StandardLibrary {
    private StandardLibrary() {}

    /** Evaluates a value as code, used by the {@code eval} standard function. */
    @FunctionalInterface
    public interface CodeEvaluator {
        Value evaluate(Value value, Environment environment);
    }

    private static final Set<String> FUNCTION_NAMES =
            Set.of(
                    "plus",
                    "minus",
                    "times",
                    "divide",
                    "head",
                    "first",
                    "tail",
                    "cons",
                    "equal",
                    "nonequal",
                    "less",
                    "lesseq",
                    "greater",
                    "greatereq",
                    "isint",
                    "isreal",
                    "isbool",
                    "isnull",
                    "isatom",
                    "islist",
                    "and",
                    "or",
                    "xor",
                    "not",
                    "eval");

    /** Names of all standard functions, predefined in every program. */
    public static Set<String> functionNames() {
        return FUNCTION_NAMES;
    }

    /** Defines every standard function in the given environment. */
    public static void link(Environment environment, CodeEvaluator evaluator) {
        define(
                environment,
                "plus",
                2,
                (arguments, caller) ->
                        Arithmetic.apply(
                                Arithmetic.Operation.PLUS, arguments.get(0), arguments.get(1)));
        define(
                environment,
                "minus",
                2,
                (arguments, caller) ->
                        Arithmetic.apply(
                                Arithmetic.Operation.MINUS, arguments.get(0), arguments.get(1)));
        define(
                environment,
                "times",
                2,
                (arguments, caller) ->
                        Arithmetic.apply(
                                Arithmetic.Operation.TIMES, arguments.get(0), arguments.get(1)));
        define(
                environment,
                "divide",
                2,
                (arguments, caller) ->
                        Arithmetic.apply(
                                Arithmetic.Operation.DIVIDE, arguments.get(0), arguments.get(1)));

        define(
                environment,
                "head",
                1,
                (arguments, caller) -> ListOperations.head(arguments.get(0)));
        define(
                environment,
                "first",
                1,
                (arguments, caller) -> ListOperations.head(arguments.get(0)));
        define(
                environment,
                "tail",
                1,
                (arguments, caller) -> ListOperations.tail(arguments.get(0)));
        define(
                environment,
                "cons",
                2,
                (arguments, caller) -> ListOperations.cons(arguments.get(0), arguments.get(1)));

        define(
                environment,
                "equal",
                2,
                (arguments, caller) ->
                        Values.bool(Comparison.equal(arguments.get(0), arguments.get(1))));
        define(
                environment,
                "nonequal",
                2,
                (arguments, caller) ->
                        Values.bool(!Comparison.equal(arguments.get(0), arguments.get(1))));

        defineComparison(environment, "less", comparison -> comparison < 0);
        defineComparison(environment, "lesseq", comparison -> comparison <= 0);
        defineComparison(environment, "greater", comparison -> comparison > 0);
        defineComparison(environment, "greatereq", comparison -> comparison >= 0);

        define(
                environment,
                "isint",
                1,
                (arguments, caller) -> Values.bool(Predicates.isInt(arguments.get(0))));
        define(
                environment,
                "isreal",
                1,
                (arguments, caller) -> Values.bool(Predicates.isReal(arguments.get(0))));
        define(
                environment,
                "isbool",
                1,
                (arguments, caller) -> Values.bool(Predicates.isBool(arguments.get(0))));
        define(
                environment,
                "isnull",
                1,
                (arguments, caller) -> Values.bool(Predicates.isNull(arguments.get(0))));
        define(
                environment,
                "isatom",
                1,
                (arguments, caller) -> Values.bool(Predicates.isAtom(arguments.get(0))));
        define(
                environment,
                "islist",
                1,
                (arguments, caller) -> Values.bool(Predicates.isList(arguments.get(0))));

        define(
                environment,
                "and",
                2,
                (arguments, caller) -> Logic.and(arguments.get(0), arguments.get(1)));
        define(
                environment,
                "or",
                2,
                (arguments, caller) -> Logic.or(arguments.get(0), arguments.get(1)));
        define(
                environment,
                "xor",
                2,
                (arguments, caller) -> Logic.xor(arguments.get(0), arguments.get(1)));
        define(environment, "not", 1, (arguments, caller) -> Logic.not(arguments.get(0)));

        define(
                environment,
                "eval",
                1,
                (arguments, caller) -> evaluator.evaluate(arguments.get(0), caller));
    }

    private static void defineComparison(
            Environment environment, String name, ComparisonPredicate predicate) {
        define(
                environment,
                name,
                2,
                (arguments, caller) -> {
                    int comparison = Comparison.compare(arguments.get(0), arguments.get(1), name);
                    return Values.bool(predicate.test(comparison));
                });
    }

    private static void define(
            Environment environment, String name, int arity, BuiltinFunction function) {
        environment.define(name, new BuiltinValue(name, arity, function));
    }

    @FunctionalInterface
    private interface ComparisonPredicate {
        boolean test(int comparison);
    }
}
