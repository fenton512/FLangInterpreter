package ru.lapolitia.interpreter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.lapolitia.ast.Program;
import ru.lapolitia.interpreter.value.ValuePrinter;
import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.parser.Parser;
import ru.lapolitia.semantic.ExpressionSimplifier;
import ru.lapolitia.semantic.SemanticAnalyzer;
import ru.lapolitia.semantic.SemanticError;

/** Error messages of every kind must carry the position of the error-bearing lexeme. */
class ErrorLocationTest {
    private static Program parse(String source) throws IOException {
        Parser parser = new Parser(source);
        Program program = parser.parse();
        assertTrue(!parser.hasErrors(), () -> "parse failed for: " + source);
        return program;
    }

    @Test
    void lexicalErrorsCarryThePositionOfTheOffendingCharacter() throws IOException {
        Parser parser = new Parser("((*)\n");
        parser.parse();
        assertTrue(parser.hasErrors());
        assertEquals(
                List.of("Error in line 1, character 3: Unexpected character: *"),
                parser.getErrors());

        Parser numberParser = new Parser("(setq x 12a)");
        numberParser.parse();
        assertTrue(numberParser.hasErrors());
        assertEquals(
                List.of("Error in line 1, character 11: Unexpected character 'a' in number"),
                numberParser.getErrors());
    }

    @Test
    void syntaxErrorsCarryThePositionOfTheUnexpectedToken() throws IOException {
        Parser parser = new Parser("(setq x 56 54)");
        parser.parse();
        assertTrue(parser.hasErrors());
        assertEquals(
                List.of(
                        "Syntax error in line 1, character 12: unexpected NUMBER, expecting"
                                + " RIGHT_PAREN"),
                parser.getErrors());

        Parser eofParser = new Parser("(setq x 12");
        eofParser.parse();
        assertTrue(eofParser.hasErrors());
        assertEquals(
                List.of(
                        "Syntax error in line 1, character 11: unexpected end of file, expecting"
                                + " RIGHT_PAREN"),
                eofParser.getErrors());
    }

    @Test
    void semanticErrorsCarryThePositionOfTheOffendingIdentifier() throws IOException {
        List<SemanticError> errors =
                new SemanticAnalyzer().analyze(parse("(setq x 1)\n(plus missingValue 1)"));

        assertEquals(1, errors.size());
        assertEquals("unknown identifier: missingValue", errors.get(0).message());
        assertEquals(new SourcePosition(2, 7), errors.get(0).position());
    }

    @Test
    void runtimeErrorsCarryThePositionOfTheOffendingExpression() throws IOException {
        Program program = parse("(plus 1 2)\n(divide 1 0)");
        RuntimeError error =
                assertThrows(RuntimeError.class, () -> new Interpreter().evaluate(program));
        assertEquals("divide: division by zero", error.getMessage());
        assertEquals(new SourcePosition(2, 2), error.position());
    }

    @Test
    void runtimeErrorsInCallsPointAtTheCalledFunction() throws IOException {
        Program program = parse("(plus true 1)");
        RuntimeError error =
                assertThrows(RuntimeError.class, () -> new Interpreter().evaluate(program));
        assertEquals("plus: expected a number, got bool", error.getMessage());
        assertEquals(new SourcePosition(1, 2), error.position());
    }

    @Test
    void transformedProgramsKeepErrorPositions() throws IOException {
        Program original = parse("(setq x 1)\n(plus x (divide 1 0))");
        Program simplified = (Program) original.accept(new ExpressionSimplifier());
        RuntimeError error =
                assertThrows(RuntimeError.class, () -> new Interpreter().evaluate(simplified));
        assertEquals("divide: division by zero", error.getMessage());
        assertEquals(new SourcePosition(2, 10), error.position());
    }

    @Test
    void runtimeErrorsInProgInitializersCarryTheirPosition() throws IOException {
        Program program = parse("(prog ((x (plus true 1))) x)");
        RuntimeError error =
                assertThrows(RuntimeError.class, () -> new Interpreter().evaluate(program));
        assertEquals("plus: expected a number, got bool", error.getMessage());
        assertEquals(new SourcePosition(1, 12), error.position());
    }

    @Test
    void reportedValueIsUnaffectedByPositions() throws IOException {
        Program program = parse("(setq x 1)\n(plus x 2)");
        assertEquals("3", ValuePrinter.format(new Interpreter().evaluate(program)));
    }
}
