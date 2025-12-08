package lexer;

public class Token {
    public enum Type {
        SWITCH, CASE, DEFAULT, BREAK, VAR, LET, CONST,
        LPAR, RPAR, LBRACE, RBRACE, COLON, SEMICOLON, COMMA,
        ASSIGN, PLUS, MINUS, MUL, DIV, LT, GT, LE, GE, EQ, NEQ,
        NUMBER, STRING, IDENTIFIER,
        EOF, UNKNOWN
    }

    public final Type type;
    public final String lexeme;
    public final int line;
    public final int column;

    public Token(Type type, String lexeme, int line, int column) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
        this.column = column;
    }

    @Override
    public String toString() {
        return String.format("%s('%s') @ %d:%d", type, lexeme, line, column);
    }
}
