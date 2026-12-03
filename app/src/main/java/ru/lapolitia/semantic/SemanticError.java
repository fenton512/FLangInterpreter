package ru.lapolitia.semantic;

import ru.lapolitia.lexer.SourcePosition;

/** A semantic error together with the source position of the error-bearing expression. */
public record SemanticError(String message, SourcePosition position) {}
