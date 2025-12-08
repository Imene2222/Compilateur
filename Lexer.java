package lexer;

import java.util.*;

public class Lexer {
    private final String input;
    private int pos = 0;
    private int line = 1;
    private int col = 1;

    private static final Map<String, Token.Type> keywords = new HashMap<>();
    static {
        keywords.put("switch", Token.Type.SWITCH);
        keywords.put("case", Token.Type.CASE);
        keywords.put("default", Token.Type.DEFAULT);
        keywords.put("break", Token.Type.BREAK);
        keywords.put("var", Token.Type.VAR);
        keywords.put("let", Token.Type.LET);
        keywords.put("const", Token.Type.CONST);
    }

    public Lexer(String input) { this.input = input; }

    private char peek() { return pos < input.length() ? input.charAt(pos) : '\0'; }
    private char next() {
        char c = peek(); pos++;
        if (c == '\n') { line++; col = 1; } else col++;
        return c;
    }

    private boolean match(char expected) {
        if (peek() == expected) { next(); return true; }
        return false;
    }

    private void skipWhitespaceAndComments() {
        while (true) {
            char c = peek();
            if (" \t\r\n".indexOf(c)>=0) { next(); continue; }
            if (c=='/' && pos+1<input.length() && input.charAt(pos+1)=='/') {
                next(); next();
                while(peek()!='\n' && peek()!='\0') next();
                continue;
            }
            if (c=='/' && pos+1<input.length() && input.charAt(pos+1)=='*') {
                next(); next();
                while(!(peek()=='*' && pos+1<input.length() && input.charAt(pos+1)=='/')) {
                    if (peek()=='\0') return;
                    next();
                }
                next(); next();
                continue;
            }
            break;
        }
    }

    public Token nextToken() {
        skipWhitespaceAndComments();
        int tokLine=line, tokCol=col;
        char c=peek();
        if (c=='\0') return new Token(Token.Type.EOF,"",tokLine,tokCol);

        switch(c){
            case '(': next(); return new Token(Token.Type.LPAR,"(",tokLine,tokCol);
            case ')': next(); return new Token(Token.Type.RPAR,")",tokLine,tokCol);
            case '{': next(); return new Token(Token.Type.LBRACE,"{",tokLine,tokCol);
            case '}': next(); return new Token(Token.Type.RBRACE,"}",tokLine,tokCol);
            case ':': next(); return new Token(Token.Type.COLON,":",tokLine,tokCol);
            case ';': next(); return new Token(Token.Type.SEMICOLON,";",tokLine,tokCol);
            case ',': next(); return new Token(Token.Type.COMMA,",",tokLine,tokCol);
            case '+': next(); return new Token(Token.Type.PLUS,"+",tokLine,tokCol);
            case '-': next(); return new Token(Token.Type.MINUS,"-",tokLine,tokCol);
            case '*': next(); return new Token(Token.Type.MUL,"*",tokLine,tokCol);
            case '/': next(); return new Token(Token.Type.DIV,"/",tokLine,tokCol);
            case '<': next(); if(match('=')) return new Token(Token.Type.LE,"<=",tokLine,tokCol); else return new Token(Token.Type.LT,"<",tokLine,tokCol);
            case '>': next(); if(match('=')) return new Token(Token.Type.GE,">=",tokLine,tokCol); else return new Token(Token.Type.GT,">",tokLine,tokCol);
            case '=': next(); if(match('=')) return new Token(Token.Type.EQ,"==",tokLine,tokCol); else return new Token(Token.Type.ASSIGN,"=",tokLine,tokCol);
            case '!': next(); if(match('=')) return new Token(Token.Type.NEQ,"!=",tokLine,tokCol); else return new Token(Token.Type.UNKNOWN,"!",tokLine,tokCol);
            case '"':
                next();
                StringBuilder sb=new StringBuilder();
                while(peek()!='"' && peek()!='\0'){
                    if(peek()=='\\'){ next(); if(peek()!='\0') sb.append(next()); }
                    else sb.append(next());
                }
                if(peek()=='"') next();
                return new Token(Token.Type.STRING,sb.toString(),tokLine,tokCol);
        }

        if (Character.isDigit(c)){
            StringBuilder sb=new StringBuilder();
            while(Character.isDigit(peek())) sb.append(next());
            if(peek()=='.'){ sb.append(next()); while(Character.isDigit(peek())) sb.append(next()); }
            return new Token(Token.Type.NUMBER,sb.toString(),tokLine,tokCol);
        }

        if (Character.isLetter(c) || c=='_' || c=='$'){
            StringBuilder sb=new StringBuilder();
            while(Character.isLetterOrDigit(peek()) || peek()=='_' || peek()=='$') sb.append(next());
            String lex=sb.toString();
            return new Token(keywords.getOrDefault(lex,Token.Type.IDENTIFIER),lex,tokLine,tokCol);
        }

        next();
        return new Token(Token.Type.UNKNOWN,String.valueOf(c),tokLine,tokCol);
    }
}
