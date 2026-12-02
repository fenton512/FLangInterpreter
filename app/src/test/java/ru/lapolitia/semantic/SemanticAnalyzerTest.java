package ru.lapolitia.semantic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.lapolitia.ast.Program;
import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.parser.Parser;

class SemanticAnalyzerTest {
    private static Program parse(String source) throws IOException {
        Parser parser = new Parser(source);
        Program program = parser.parse();
        assertFalse(parser.hasErrors(), () -> "parse failed for: " + source);
        return program;
    }

    private static List<SemanticError> analyze(String source) throws IOException {
        return new SemanticAnalyzer().analyze(parse(source));
    }

    @Test
    void allowsStandardFunctionsAsOrdinaryIdentifiers() throws IOException {
        String source =
                """
                (func foldl (f acc lst)
                    (cond (isnull lst) acc
                        (foldl f (f acc (head lst)) (tail lst))))
                (setq lst '(1 2 3 4 5))
                (foldl plus 0 lst)
                """;
        assertTrue(analyze(source).isEmpty());

        String stored = "(setq add plus) (add 1 2)";
        assertTrue(analyze(stored).isEmpty());
    }

    @Test
    void stillReportsUnknownIdentifiers() throws IOException {
        List<SemanticError> errors = analyze("(plus missingValue 1)");
        assertEquals(1, errors.size());
        assertEquals("unknown identifier: missingValue", errors.get(0).message());
    }

    @Test
    void keepsStandardFunctionNamesReserved() throws IOException {
        List<SemanticError> errors = analyze("(setq plus 5)");
        assertEquals(1, errors.size());
        assertEquals("cannot assign to reserved name: plus", errors.get(0).message());
        assertEquals(new SourcePosition(1, 7), errors.get(0).position());
    }
}
