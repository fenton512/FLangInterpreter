package ru.lapolitia.lexer;

public enum TokenType {
    QUOTE,
    SETQ,
    FUNC,
    LAMBDA,
    PROG,
    COND,
    WHILE,
    RETURN,
    BREAK,

    LEFT_PAREN,
    RIGHT_PAREN,
    QUOTE_SYM,

    NULL,
    NUMBER,
    IDENTIFIER,
    TRUE,
    FALSE,

    EOF
}
