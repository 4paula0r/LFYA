package org.example;

// Token léxico
public class Token {
    public final String type;   // KEYWORD, IDENTIFIER, NUMBER, ...
    public final String value;  // lexema
    public final int line;
    public final int column;

    public Token(String type, String value, int line, int column) {
        this.type = type; this.value = value; this.line = line; this.column = column;
    }
    @Override public String toString() {
        return String.format("<%s, '%s', Ln:%d, Col:%d>", type, value, line, column);
    }
}
