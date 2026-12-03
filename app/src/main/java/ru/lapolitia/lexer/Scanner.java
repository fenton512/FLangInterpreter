package ru.lapolitia.lexer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ru.lapolitia.parser.FParser.Lexer;
import ru.lapolitia.parser.FParser.Location;
import ru.lapolitia.parser.TokenMapper;

public class Scanner implements Lexer {
    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();

    private static final Map<String, TokenType> keywords;
    private static final TokenMapper mapper;

    static {
        keywords = new HashMap<>();
        keywords.put("quote", TokenType.QUOTE);
        keywords.put("setq", TokenType.SETQ);
        keywords.put("func", TokenType.FUNC);
        keywords.put("lambda", TokenType.LAMBDA);
        keywords.put("prog", TokenType.PROG);
        keywords.put("cond", TokenType.COND);
        keywords.put("while", TokenType.WHILE);
        keywords.put("return", TokenType.RETURN);
        keywords.put("break", TokenType.BREAK);
        keywords.put("true", TokenType.TRUE);
        keywords.put("false", TokenType.FALSE);
        keywords.put("null", TokenType.NULL);
        mapper = new TokenMapper();
    }

    private int start = 0;
    private int current = 0;
    private int line = 1;

    private int column = 1;

    private SourcePosition tokenStartPosition = new SourcePosition(1, 1);
    private Object currentValue;

    public Scanner(String source) {
        this.source = source;
    }

    @Override
    public Object getLVal() {
        return currentValue;
    }

    @Override
    public SourcePosition getStartPos() {
        return tokenStartPosition;
    }

    @Override
    public SourcePosition getEndPos() {
        return new SourcePosition(line, column);
    }

    public List<String> getErrors() {
        return List.copyOf(errors);
    }

    /** Tokens scanned so far, including EOF when the end of the source was reached. */
    public List<Token> getTokens() {
        return List.copyOf(tokens);
    }

    @Override
    public int yylex() throws java.io.IOException {
        start = current;
        currentValue = null;
        tokenStartPosition = new SourcePosition(line, column);

        if (isEnd()) {
            addToken(TokenType.EOF);
            return mapper.mapToParser(TokenType.EOF);
        }

        char ch = getNextChar();
        switch (ch) {
            case '(' -> {
                addToken(TokenType.LEFT_PAREN);
                return mapper.mapToParser(TokenType.LEFT_PAREN);
            }
            case ')' -> {
                addToken(TokenType.RIGHT_PAREN);
                return mapper.mapToParser(TokenType.RIGHT_PAREN);
            }
            case '\'' -> {
                addToken(TokenType.QUOTE_SYM);
                return mapper.mapToParser(TokenType.QUOTE_SYM);
            }
            case '-', '+' -> {
                if (isDigit(skip())) {
                    getNextChar();
                    return parceNumber();
                } else {
                    lexError("Unexpected " + ch, tokenStartPosition);
                    return Lexer.YYerror;
                }
            }
            case '/' -> {
                while (skip() != '\n' && !isEnd()) getNextChar();
                return yylex();
            }

            case ' ', '\r', '\t' -> {
                while (skip() == ' ' || skip() == '\r' || skip() == '\t' && !isEnd()) getNextChar();
                return yylex();
            }

            case '\n' -> {
                ++line;
                column = 1;
                return yylex();
            }

            default -> {
                if (isDigit(ch)) {
                    return parceNumber();
                } else if (isLetter(ch) || isSpecialChar(ch)) {
                    return parceIdentifier();
                } else {
                    lexError("Unexpected character: " + ch, tokenStartPosition);
                    return Lexer.YYerror;
                }
            }
        }
    }

    @Override
    public void yyerror(Location location, String msg) {
        SourcePosition position =
                location != null && location.begin != null ? location.begin : tokenStartPosition;
        errors.add("Syntax error " + formatLocation(position) + ": " + normalizeSyntaxError(msg));
    }

    private void lexError(String message, SourcePosition position) {
        errors.add("Error " + formatLocation(position) + ": " + message);
    }

    private static String formatLocation(SourcePosition position) {
        return "in line " + position.line() + ", character " + position.column();
    }

    /** 1-based position of the next character to be consumed. */
    private static String normalizeSyntaxError(String message) {
        String prefix = "syntax error, ";
        return message.startsWith(prefix) ? message.substring(prefix.length()) : message;
    }

    private boolean isEnd() {
        return current == source.length();
    }

    private int parceIdentifier() {
        while (isIdentifierChar(skip())) {
            getNextChar();
        }

        String text = source.substring(start, current);
        TokenType type = keywords.get(text);
        if (type == null) {
            type = TokenType.IDENTIFIER;
        }

        if (type == TokenType.FALSE) {
            currentValue = false;
            addToken(type, false);
            return mapper.mapToParser(TokenType.FALSE);
        } else if (type == TokenType.TRUE) {
            currentValue = true;
            addToken(type, true);
            return mapper.mapToParser(TokenType.TRUE);
        } else if (type == TokenType.IDENTIFIER) {
            currentValue = text;
            addToken(type, text);
            return mapper.mapToParser(type);
        } else {
            addToken(type);
            return mapper.mapToParser(type);
        }
    }

    private boolean isLetter(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
    }

    private boolean isSpecialChar(char ch) {
        return ch == '_' || ch == '-' || ch == '?' || ch == '!';
    }

    private boolean isIdentifierChar(char ch) {
        return isDigit(ch) || isLetter(ch) || isSpecialChar(ch);
    }

    private int parceNumber() {
        while (isDigit(skip())) {
            getNextChar();
        }

        if (skip() == '.' && isDigit(skipNext())) {
            getNextChar();
        } else if (isInvalidAfterDigit(skip())) {
            lexError(
                    "Unexpected character '" + skip() + "' in number",
                    new SourcePosition(line, column));
            currentValue = numberToken();
            addToken(TokenType.NUMBER, currentValue);
            getNextChar();
            return Lexer.YYerror;
        }

        while (isDigit(skip())) {
            getNextChar();
        }
        if (isInvalidAfterDigit(skip())) {
            lexError(
                    "Unexpected character '" + skip() + "' in number",
                    new SourcePosition(line, column));
            currentValue = numberToken();
            addToken(TokenType.NUMBER, currentValue);
            getNextChar();
            return Lexer.YYerror;
        }

        currentValue = numberToken();
        addToken(TokenType.NUMBER, currentValue);
        return mapper.mapToParser(TokenType.NUMBER);
    }

    private NumberToken numberToken() {
        String text = source.substring(start, current);
        return new NumberToken(Double.parseDouble(text), !text.contains("."));
    }

    private Character skipNext() {
        if (current + 1 >= source.length()) return '\0';
        return source.charAt(current + 1);
    }

    private Boolean isDigit(Character ch) {
        return '0' <= ch && ch <= '9';
    }

    private boolean isInvalidAfterDigit(Character ch) {
        return ch != '(' && ch != ')' && ch != ' ' && ch != '\n' && ch != '\0';
    }

    private Character skip() {
        if (isEnd()) return '\0';
        return source.charAt(current);
    }

    private Character getNextChar() {
        char ch = source.charAt(current++);
        column++;
        return ch;
    }

    private void addToken(TokenType type) {
        addToken(type, null);
    }

    private void addToken(TokenType type, Object literal) {
        String text = source.substring(start, current);
        tokens.add(new Token(type, text, literal, line));
    }
}
