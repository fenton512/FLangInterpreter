package ru.lapolitia.parser;

import ru.lapolitia.lexer.TokenType;
import ru.lapolitia.parser.FParser.Lexer;

public class TokenMapper {

    public TokenMapper() {}

    public int mapToParser(TokenType type) {
        return switch (type) {
            case QUOTE -> Lexer.QUOTE;
            case SETQ -> Lexer.SETQ;
            case FUNC -> Lexer.FUNC;
            case LAMBDA -> Lexer.LAMBDA;
            case PROG -> Lexer.PROG;
            case COND -> Lexer.COND;
            case WHILE -> Lexer.WHILE;
            case RETURN -> Lexer.RETURN;
            case BREAK -> Lexer.BREAK;

            case LEFT_PAREN -> Lexer.LEFT_PAREN;
            case RIGHT_PAREN -> Lexer.RIGHT_PAREN;
            case QUOTE_SYM -> Lexer.QUOTE_SYM;

            case NULL -> Lexer.NULL;
            case NUMBER -> Lexer.NUMBER;
            case IDENTIFIER -> Lexer.IDENTIFIER;
            case TRUE -> Lexer.TRUE;
            case FALSE -> Lexer.FALSE;

            case EOF -> Lexer.YYEOF;
        };
    }
}
