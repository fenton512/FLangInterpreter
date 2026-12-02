package ru.lapolitia.interpreter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.lapolitia.ast.Program;
import ru.lapolitia.interpreter.value.ValuePrinter;
import ru.lapolitia.parser.Parser;

class InterpreterTest {
    private static Program parse(String source) throws IOException {
        Parser parser = new Parser(source);
        Program program = parser.parse();
        assertFalse(parser.hasErrors(), () -> "parse failed for: " + source);
        return program;
    }

    private static String evalText(String source) throws IOException {
        return ValuePrinter.format(new Interpreter().evaluate(parse(source)));
    }

    private static List<String> evalAll(String source) throws IOException {
        return new Interpreter()
                .evaluateAll(parse(source)).stream().map(ValuePrinter::format).toList();
    }

    @Test
    void evaluatesArithmeticAndPreservesNumberKinds() throws IOException {
        assertEquals("3", evalText("(plus 1 2)"));
        assertEquals("3.5", evalText("(plus 1 2.5)"));
        assertEquals("3", evalText("(divide 7 2)"));
        assertEquals("3.5", evalText("(divide 7 2.0)"));
        assertEquals("6", evalText("(minus 10 (divide 8 2))"));
        assertEquals("-2", evalText("(plus -5 3)"));

        assertEquals("true", evalText("(isint 1)"));
        assertEquals("false", evalText("(isint 1.0)"));
        assertEquals("true", evalText("(isreal 1.0)"));
        assertEquals("true", evalText("(isint (plus 1 2))"));
        assertEquals("true", evalText("(isreal (divide 7.0 2))"));
        assertEquals("3", evalText("(plus 1.0 2.0)"));
        assertEquals("true", evalText("(isreal (plus 1.0 2.0))"));
    }

    @Test
    void evaluatesListBuiltins() throws IOException {
        assertEquals("1", evalText("(head (cons 1 null))"));
        assertEquals("1", evalText("(first (1 2))"));
        assertEquals("(2 3)", evalText("(tail (1 2 3))"));
        assertEquals("(1 2 3)", evalText("(cons 1 (2 3))"));
        assertEquals("(1)", evalText("(cons 1 null)"));
        assertEquals("null", evalText("(tail (1))"));
        assertEquals("(1 2 3)", evalText("(1 2 3)"));
    }

    @Test
    void passesStandardFunctionsAsArguments() throws IOException {
        String source =
                """
                (func foldl (f acc lst)
                    (cond (isnull lst) acc
                        (foldl f (f acc (head lst)) (tail lst))))
                (foldl plus 0 (1 2 3 4 5))
                """;
        assertEquals("15", evalText(source));

        // A standard function can also be stored in a variable and called through it.
        assertEquals(List.of("<builtin plus>", "3"), evalAll("(setq add plus) (add 1 2)"));
    }

    @Test
    void distinguishesApplicationsFromSequences() throws IOException {
        assertEquals("8", evalText("((lambda (a) (plus a a)) 4)"));
        assertEquals("3", evalText("((lambda () (plus 1 2)))"));
        assertEquals("(1 2)", evalText("((setq x 1) (plus x 1))"));
        assertEquals("(5 6)", evalText("(func f () ((setq x 5) (plus x 1))) (f)"));
    }

    @Test
    void closuresCaptureTheirLexicalEnvironment() throws IOException {
        String source =
                """
                (func makeIncrement (additor)
                    (return (lambda (x) (plus x additor))))
                (setq increment5 (makeIncrement 5))
                (increment5 10)
                """;
        assertEquals("15", evalText(source));
    }

    @Test
    void recursiveLocalClosureWorks() throws IOException {
        String source =
                """
                (func reverse (lst)
                    ((setq helper
                        (lambda (lst cur)
                            (cond
                                (isnull lst) cur
                                (helper (tail lst) (cons (head lst) cur)))))
                    (return (helper lst null))))
                (reverse (1 2 3 4 5))
                """;
        assertEquals("(5 4 3 2 1)", evalText(source));
    }

    @Test
    void setqShadowsOuterBindings() throws IOException {
        String source =
                """
                (setq g 10)
                (func f (g) ((setq g 5) (plus g 1)))
                (f 99)
                (plus g 0)
                """;
        assertEquals(List.of("10", "<closure>", "(5 6)", "10"), evalAll(source));
    }

    @Test
    void progReturnsNullOnCompletionAndKeepsItsOwnFrame() throws IOException {
        String source =
                """
                (setq x 1)
                (prog (x)
                    (setq x 2)
                    x)
                (plus x 0)
                """;
        assertEquals(List.of("1", "null", "1"), evalAll(source));

        String withReturn =
                """
                (setq x 1)
                (func f ()
                    (prog (x)
                        (setq x 2)
                        (return x)))
                (f)
                (plus x 0)
                """;
        assertEquals(List.of("1", "<closure>", "2", "1"), evalAll(withReturn));
    }

    @Test
    void progLocalsSupportLispStyleInitializers() throws IOException {
        // A bare name is bound to null.
        assertEquals("null", evalText("(prog (x) x)"));
        // An initializer is evaluated before binding, so it sees the outer variable.
        assertEquals("10", evalText("(setq x 10) (prog ((x x)) (return x))"));
        assertEquals("6", evalText("(setq a 5) (prog ((x (plus a 1))) (return x))"));
        // A fresh local with an initializer does not require an outer binding.
        assertEquals("7", evalText("(prog ((x 7)) (return x))"));
        // Running off the end of the body returns null even with initializers.
        assertEquals("null", evalText("(prog ((x 7)) x)"));
    }

    @Test
    void progSetqMutatesOuterBindingsUnlessShadowedByLocals() throws IOException {
        // An undeclared name inside prog mutates the outer binding.
        assertEquals(
                List.of("5", "null", "10"),
                evalAll("(setq g 5) (prog () ((setq g 10) g)) (plus g 0)"));
        // A name declared in the locals list shadows the outer binding and protects it.
        assertEquals(
                List.of("5", "null", "5"),
                evalAll("(setq g 5) (prog (g) ((setq g 10) g)) (plus g 0)"));
        // A setq-created fresh name stays local to the prog.
        assertEquals("null", evalText("(prog () ((setq local 42) local))"));
        assertThrows(
                RuntimeError.class,
                () -> evalText("(prog () ((setq local 42) local)) (plus local 0)"));
    }

    @Test
    void progLocalsCanCaptureOuterValuesWithInitializers() throws IOException {
        String source =
                """
                (setq outer 5)
                (func f (outer) (prog ((outer outer)) (return outer)))
                (f 9)
                (plus outer 0)
                """;
        assertEquals(List.of("5", "<closure>", "9", "5"), evalAll(source));

        // A bare local no longer captures the outer binding: it defaults to null.
        assertEquals("null", evalText("(setq outer 5) (prog (outer) (return outer))"));

        // return from a prog is a value of that prog, even at the top level.
        assertEquals("7", evalText("(prog () (return 7))"));
    }

    @Test
    void progEdgeCases() throws IOException {
        // A closure escapes the prog and still sees its local binding.
        assertEquals("5", evalText("(setq f null) (prog ((x 5)) (setq f (lambda () x))) (f)"));
        // Initializers run left to right in the outer scope.
        assertEquals("2", evalText("(prog ((a (setq g 1)) (b (setq g (plus g 1)))) (return g))"));
        // An initializer referencing a same-named outer variable sees the outer one (LET-like).
        assertEquals("6", evalText("(setq x 5) (prog ((x (plus x 1))) (return x))"));
        // return inside an initializer exits the enclosing function, not the prog.
        assertEquals("5", evalText("(func f () (prog ((x (return 5))) x)) (f)"));
        // break inside an initializer exits the enclosing while loop.
        assertEquals("1", evalText("(setq i 0) (while true (prog ((x (break))) x)) (plus i 1)"));
        // A nested prog mutates the enclosing prog's local via setq.
        assertEquals("2", evalText("(prog ((x 1)) (prog () (setq x 2)) (return x))"));
        // An initializer is folded by the optimizer only when constant; results stay equivalent.
        assertEquals("15", evalText("(prog ((x (plus 1 2))) (return (times x 5)))"));
    }

    @Test
    void tailRecursionReusesStackFrames() throws IOException {
        String count =
                """
                (func count (n acc)
                    (cond (equal n 0) acc
                        (count (minus n 1) (plus acc 1))))
                (count 100000 0)
                """;
        assertEquals("100000", evalText(count));
    }

    @Test
    void tailRecursionWorksThroughAllTailPositions() throws IOException {
        // Mutual tail recursion.
        assertEquals(
                "true",
                evalText(
                        """
                        (func isEven (n) (cond (equal n 0) true (isOdd (minus n 1))))
                        (func isOdd (n) (cond (equal n 0) false (isEven (minus n 1))))
                        (isEven 100000)
                        """));
        // Through return.
        assertEquals(
                "100000",
                evalText(
                        """
                        (func f (n acc)
                            (cond (equal n 0) acc (return (f (minus n 1) (plus acc 1)))))
                        (f 100000 0)
                        """));
        // Through prog (the prog's own value stays null on fall-through).
        assertEquals(
                "null",
                evalText(
                        """
                        (func f (n)
                            (prog () (cond (equal n 0) (return null) (f (minus n 1)))))
                        (f 100000)
                        """));
        // Through the eval builtin.
        assertEquals(
                "0",
                evalText(
                        """
                        (func f (n) (cond (equal n 0) 0 (eval '(f (minus n 1)))))
                        (f 100000)
                        """));
        // Through a closure stored in a variable.
        assertEquals(
                "100000",
                evalText(
                        """
                        (setq g (lambda (n acc)
                            (cond (equal n 0) acc (g (minus n 1) (plus acc 1)))))
                        (g 100000 0)
                        """));
    }

    @Test
    void tailCallSequenceValuesWrapCorrectly() throws IOException {
        assertEquals(
                "(1 2)",
                evalText("(func f (n) ((setq x 1) (cond (equal n 0) 2 (f (minus n 1))))) (f 0)"));
        assertEquals(
                "(2 (1 (0 2)))",
                evalText("(func f (n) ((setq x n) (cond (equal n 0) 2 (f (minus n 1))))) (f 2)"));
    }

    @Test
    void tailRecursionKeepsClosureCaptureCorrect() throws IOException {
        String source =
                """
                (setq cls null)
                (func collect (n)
                    (prog ()
                        (cond (equal n 0) null
                            ((setq cls (cons (lambda () n) cls))
                             (collect (minus n 1))))))
                (collect 3)
                (setq f1 (head cls))
                (f1)
                (setq f2 (head (tail cls)))
                (f2)
                (setq f3 (head (tail (tail cls))))
                (f3)
                """;
        List<String> results = evalAll(source);
        // Each captured closure must still see the iteration it was created in.
        assertEquals("1", results.get(4));
        assertEquals("2", results.get(6));
        assertEquals("3", results.get(8));
    }

    @Test
    void foldlOverLongListUsesTailRecursion() throws IOException {
        String source =
                """
                (func foldl (f acc lst)
                    (cond (isnull lst) acc
                        (foldl f (f acc (head lst)) (tail lst))))
                (setq lst null)
                (setq i 50000)
                (while (greater i 0)
                    ((setq lst (cons i lst))
                     (setq i (minus i 1))))
                (foldl plus 0 lst)
                """;
        assertEquals("1250025000", evalText(source));
    }

    @Test
    void whileLoopAndBreakWork() throws IOException {
        String source =
                """
                (setq lst null)
                (setq i 9)
                (while true
                    ((cond (equal i 5)
                    (break))
                    (setq lst (cons i lst))
                    (setq i (minus i 1))))
                lst
                """;
        assertEquals("(6 7 8 9)", evalText(source));
    }

    @Test
    void condAndReturnWork() throws IOException {
        assertEquals("10", evalText("(cond true 10 20)"));
        assertEquals("20", evalText("(cond false 10 20)"));
        assertEquals("null", evalText("(cond false 10)"));
        assertEquals("5", evalText("(func f (x) ((return (plus x 1)) 0)) (f 4)"));

        // return belongs to the nearest lambda, not the enclosing function.
        assertEquals("(1 2)", evalText("(func outer () (((lambda () (return 1))) 2)) (outer)"));
    }

    @Test
    void quoteAndEvalWork() throws IOException {
        assertEquals("x", evalText("'x"));
        assertEquals("(plus 2 3)", evalText("'(plus 2 3)"));
        assertEquals("5", evalText("(eval '(plus 2 3))"));
        assertEquals(
                List.of("2", "2", "2", "(1 2)", "5"),
                evalAll("(setq x 2) (eval 'x) (eval 2) (eval (1 2)) (eval '(plus 2 3))"));
        assertEquals("1", evalText("(eval '(setq x 1))"));
    }

    @Test
    void evaluatesEqualityAndPredicates() throws IOException {
        assertEquals("true", evalText("(equal 1 1.0)"));
        assertEquals("true", evalText("(equal (1 2) (1 2))"));
        assertEquals("false", evalText("(equal (1 2) (1 2 3))"));
        assertEquals("true", evalText("(equal null null)"));
        assertEquals("false", evalText("(equal null (1))"));

        assertEquals("true", evalText("(isatom 1)"));
        assertEquals("false", evalText("(isatom null)"));
        assertEquals("false", evalText("(isatom (1))"));
        assertEquals("true", evalText("(islist (1))"));
        assertEquals("false", evalText("(islist null)"));
        assertEquals("true", evalText("(isbool true)"));
        assertEquals("true", evalText("(isnull null)"));
    }

    @Test
    void evaluatesLogicalOperatorsAndBooleanComparisons() throws IOException {
        assertEquals("true", evalText("(and true (not false))"));
        assertEquals("true", evalText("(or false true)"));
        assertEquals("true", evalText("(xor false true)"));
        assertEquals("false", evalText("(not true)"));
        assertEquals("true", evalText("(less false true)"));
        assertEquals("true", evalText("(greatereq true false)"));
    }

    @Test
    void reportsRuntimeErrors() {
        assertThrows(RuntimeError.class, () -> evalText("(divide 1 0)"));
        assertThrows(RuntimeError.class, () -> evalText("(divide 1.0 0.0)"));
        assertThrows(RuntimeError.class, () -> evalText("(head null)"));
        assertThrows(RuntimeError.class, () -> evalText("(tail 5)"));
        assertThrows(RuntimeError.class, () -> evalText("(plus true 1)"));
        assertThrows(RuntimeError.class, () -> evalText("(setq f 1) (f 2)"));
        assertThrows(RuntimeError.class, () -> evalText("(return 1)"));
        assertThrows(RuntimeError.class, () -> evalText("(prog ((x (plus true 1))) x)"));
        assertThrows(RuntimeError.class, () -> evalText("(break)"));
        assertThrows(RuntimeError.class, () -> evalText("((lambda (a b) a) 1)"));
        assertThrows(RuntimeError.class, () -> evalText("(eval (cons 'plus (cons 1 null)))"));
    }
}
