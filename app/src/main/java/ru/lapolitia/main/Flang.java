package ru.lapolitia.main;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import ru.lapolitia.ast.AstPrinter;
import ru.lapolitia.ast.Program;
import ru.lapolitia.interpreter.Interpreter;
import ru.lapolitia.interpreter.RuntimeError;
import ru.lapolitia.interpreter.value.Value;
import ru.lapolitia.interpreter.value.ValuePrinter;
import ru.lapolitia.lexer.SourcePosition;
import ru.lapolitia.parser.Parser;
import ru.lapolitia.semantic.ExpressionSimplifier;
import ru.lapolitia.semantic.SemanticAnalyzer;
import ru.lapolitia.semantic.SemanticError;
import ru.lapolitia.semantic.UnusedVariableRemover;

public class Flang {

    private static boolean hasError = false;

    /** Which intermediate stage outputs to print. */
    private record Stages(boolean lexer, boolean parser, boolean semantics) {}

    private static final String USAGE = "Usage: ./run.sh [-l] [-p] [-s] [-v] [path]";

    public static void main(String[] args) throws IOException {
        Interpreter interpreter = new Interpreter();
        boolean lexer = false;
        boolean parser = false;
        boolean semantics = false;
        String path = null;

        for (String arg : args) {
            switch (arg) {
                case "-l", "--lexer" -> lexer = true;
                case "-p", "--parser" -> parser = true;
                case "-s", "--semantics" -> semantics = true;
                case "-v", "--verbose" -> {
                    lexer = true;
                    parser = true;
                    semantics = true;
                }
                default -> {
                    if (arg.startsWith("-") && arg.length() > 1) {
                        // Combined short flags: -lps is the same as -l -p -s.
                        for (int index = 1; index < arg.length(); index++) {
                            switch (arg.charAt(index)) {
                                case 'l' -> lexer = true;
                                case 'p' -> parser = true;
                                case 's' -> semantics = true;
                                case 'v' -> {
                                    lexer = true;
                                    parser = true;
                                    semantics = true;
                                }
                                default -> {
                                    System.out.println(USAGE);
                                    System.exit(64);
                                }
                            }
                        }
                    } else if (path == null) {
                        path = arg;
                    } else {
                        System.out.println(USAGE);
                        System.exit(64);
                    }
                }
            }
        }

        Stages stages = new Stages(lexer, parser, semantics);

        if (path != null) {
            runFile(path, interpreter, stages);
        } else {
            runPrompt(interpreter, stages);
        }
    }

    private static void runFile(String path, Interpreter interpreter, Stages stages)
            throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(path));
        run(new String(bytes, Charset.defaultCharset()), interpreter, true, stages);
        if (hasError) System.exit(2);
    }

    private static void runPrompt(Interpreter interpreter, Stages stages) throws IOException {
        InputStreamReader input = new InputStreamReader(System.in);
        BufferedReader reader = new BufferedReader(input);

        while (true) {
            System.out.print("> ");
            if (stages.lexer() || stages.parser() || stages.semantics()) {
                // Stage sections are multi-line; start them on their own line.
                System.out.println();
            }
            String line = reader.readLine();
            if (line == null) break;
            run(line, interpreter, false, stages);
            // to prevent killing the user session
            hasError = false;
        }
    }

    private static void run(
            String sourceCode, Interpreter interpreter, boolean checkAndOptimize, Stages stages) {
        Parser parser = new Parser(sourceCode);
        try {
            var program = parser.parse();
            boolean sectionPrinted = false;

            if (stages.lexer()) {
                sectionPrinted = printSection("=== Lexer: tokens ===", sectionPrinted);
                parser.getTokens().forEach(System.out::println);
            }

            if (parser.hasErrors()) {
                if (stages.parser()) {
                    printSection("=== Parser: AST ===", sectionPrinted);
                    System.out.println(AstPrinter.print(program));
                }
                hasError = true;
                return;
            }

            if (stages.parser()) {
                sectionPrinted = printSection("=== Parser: AST ===", sectionPrinted);
                System.out.println(AstPrinter.print(program));
            }

            if (!checkAndOptimize) {
                // Prompt mode is a persistent REPL, so static checks and optimizations are
                // intentionally skipped: definitions from earlier lines are not in this program.
                // The semantics stage has no output here for the same reason.
                if (sectionPrinted) System.out.println();
                reportValues(interpreter.evaluateAll(program));
                return;
            }

            var semanticErrors = new SemanticAnalyzer().analyze(program);
            if (!semanticErrors.isEmpty()) {
                reportSemanticErrors(semanticErrors);
                return;
            }

            Program transformedProgram = (Program) program.accept(new ExpressionSimplifier());
            transformedProgram = (Program) transformedProgram.accept(new UnusedVariableRemover());
            if (stages.semantics()) {
                sectionPrinted = printSection("=== Semantics: optimized AST ===", sectionPrinted);
                System.out.println(AstPrinter.print(transformedProgram));
            }
            semanticErrors = new SemanticAnalyzer().analyze(transformedProgram);
            if (!semanticErrors.isEmpty()) {
                reportSemanticErrors(semanticErrors);
                return;
            }

            if (sectionPrinted) System.out.println();
            reportValues(interpreter.evaluateAll(transformedProgram));

        } catch (java.io.IOException e) {
            System.err.println(e.getMessage());
            hasError = true;
        } catch (RuntimeError e) {
            System.err.println(
                    "Runtime error " + formatLocation(e.position()) + ": " + e.getMessage());
            hasError = true;
        }
    }

    /** Prints a section heading, separated from a previously printed section by a blank line. */
    private static boolean printSection(String heading, boolean sectionPrinted) {
        if (sectionPrinted) {
            System.out.println();
        }
        System.out.println(heading);
        return true;
    }

    private static void reportValues(List<Value> results) {
        for (Value result : results) {
            System.out.println("=> " + ValuePrinter.format(result));
        }
    }

    private static String formatLocation(SourcePosition position) {
        if (position == null) {
            return "in unknown location";
        }
        return "in line " + position.line() + ", character " + position.column();
    }

    private static void reportSemanticErrors(List<SemanticError> semanticErrors) {
        for (SemanticError error : semanticErrors) {
            System.err.println(
                    "Semantic error " + formatLocation(error.position()) + ": " + error.message());
            hasError = true;
        }
    }

    public static void reportError(int line, String where, String message) {
        System.err.println("Error in line " + line + ": " + where + "detail" + message);
        hasError = true;
    }

    public static void reportError(int line, String message) {
        System.err.println("Error in line " + line + " detail: " + message);
        hasError = true;
    }

    public static void reportError(String message) {
        System.err.println("Error: " + message);
        hasError = true;
    }
}
