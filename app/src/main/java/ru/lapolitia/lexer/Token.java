package ru.lapolitia.lexer;

public class Token {
    final TokenType type;
    final String source;
    final Object literal;
    final int line;
    final int column;
    final int length;

    public Token(TokenType type, String source, Object literal, int line) {
        this.type = type;
        this.source = source;
        this.literal = literal;
        this.line = line;
        this.column = 0;
        this.length = 0;
    }

    public Object getLiteral() {
        if (type == TokenType.NULL) {
            return null;
        } else if (literal == null) {
            return "LIT_UNSPEC";
        }
        return literal;
    }

    @Override
    public String toString() {
        StringBuilder output = new StringBuilder(type.toString());
        if (!source.isEmpty()) {
            output.append(' ').append(source);
        }
        if (type == TokenType.NUMBER && literal instanceof NumberToken number) {
            output.append(" = ")
                    .append(
                            number.isInt()
                                    ? Long.toString((long) number.value())
                                    : Double.toString(number.value()));
        } else if (literal instanceof Boolean bool) {
            output.append(" = ").append(bool);
        }
        return output.toString();
    }
}
