package ru.lapolitia.lexer;

/**
 * A point in the source code: a 1-based line number and a 1-based column, i.e. the index of a
 * character from the beginning of its line, starting at 1.
 */
public record SourcePosition(int line, int column) {}
