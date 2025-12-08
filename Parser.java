package parser;

import lexer.Token;
import lexer.Lexer;
import java.util.*;

public class Parser {
    private final Lexer lexer;
    private Token current;
    private final List<String> errors = new ArrayList<>();

    public Parser(Lexer lexer) {
        this.lexer = lexer;
        advance();
    }

    private void advance() { current = lexer.nextToken(); }

    private void error(String msg) {
        errors.add(String.format("Error at %d:%d - %s (found '%s')", current.line, current.column, msg, current.lexeme));
    }

    public AST.Program parseProgram() {
        AST.Program prog = new AST.Program();
        while (current.type != Token.Type.EOF) {
            if (current.type == Token.Type.SWITCH) {
                AST.SwitchStmt s = parseSwitch();
                if (s != null) prog.add(s);
            } else {
                // ignorer le jeton avec avertissement
                error("Unexpected token, expecting 'switch'");
                advance();
            }
        }
        return prog;
    }

    private AST.Expr parseExpressionSimple() {
        // Analyseur d'expressions qui: traite les identificateurs, les nombres, les chaînes de caractères et les opérations binaires simples
        StringBuilder sb = new StringBuilder();
        if (current.type == Token.Type.IDENTIFIER || current.type == Token.Type.NUMBER || current.type == Token.Type.STRING) {
            sb.append(current.lexeme);
            advance();
            
            if (current.type == Token.Type.PLUS || current.type == Token.Type.MINUS || current.type == Token.Type.LT || current.type == Token.Type.GT || current.type == Token.Type.EQ || current.type == Token.Type.NEQ) {
                sb.append(' ').append(current.lexeme).append(' ');
                advance();
                if (current.type == Token.Type.IDENTIFIER || current.type == Token.Type.NUMBER || current.type == Token.Type.STRING) {
                    sb.append(current.lexeme);
                    advance();
                } else {
                    error("Expected literal or identifier after operator");
                }
            }
            return new AST.Expr(sb.toString());
        } else {
            error("Invalid expression start");
            // tentative de récupération
            advance();
            return new AST.Expr("<error>");
        }
    }

    private AST.SwitchStmt parseSwitch() {
        
        if (current.type != Token.Type.SWITCH) { error("Expected 'switch'"); return null; }
        advance();
        if (current.type != Token.Type.LPAR) { error("Expected '(' after 'switch'"); recoverTo(Token.Type.LBRACE); }
        else advance();

        AST.Expr expr = parseExpressionSimple();

        if (current.type != Token.Type.RPAR) { error("Expected ')' after switch expression"); recoverTo(Token.Type.LBRACE); }
        else advance();

        if (current.type != Token.Type.LBRACE) { error("Expected '{' to start switch body"); recoverTo(Token.Type.LBRACE); }
        if (current.type == Token.Type.LBRACE) advance();

        AST.SwitchStmt sw = new AST.SwitchStmt(expr);

       // analyser les cas/valeurs par défaut jusqu'à RBRACE
        while (current.type != Token.Type.RBRACE && current.type != Token.Type.EOF) {
            if (current.type == Token.Type.CASE) {
                advance();
                AST.Expr caseExpr = parseExpressionSimple();
                if (current.type != Token.Type.COLON) { error("Expected ':' after case expression"); recoverTo(Token.Type.COLON, Token.Type.CASE, Token.Type.DEFAULT, Token.Type.RBRACE); }
                if (current.type == Token.Type.COLON) advance();
                AST.CaseClause cc = new AST.CaseClause(caseExpr);
                // lire les instructions jusqu'à break/next case/default/}
                while (current.type != Token.Type.CASE && current.type != Token.Type.DEFAULT && current.type != Token.Type.RBRACE && current.type != Token.Type.EOF) {
                    if (current.type == Token.Type.BREAK) {
                        advance();
                        if (current.type == Token.Type.SEMICOLON) advance();
                        break;
                    } else {
                        // Collecte d'une représentation simple de l'instruction jusqu'au point-virgule
                        StringBuilder st = new StringBuilder();
                        while (current.type != Token.Type.SEMICOLON && current.type != Token.Type.CASE && current.type != Token.Type.DEFAULT && current.type != Token.Type.RBRACE && current.type != Token.Type.EOF) {
                            st.append(current.lexeme).append(' ');
                            advance();
                        }
                        if (current.type == Token.Type.SEMICOLON) advance();
                        String s = st.toString().trim();
                        if (!s.isEmpty()) cc.statements.add(s);
                    }
                }
                sw.cases.add(cc);
            } else if (current.type == Token.Type.DEFAULT) {
                advance();
                if (current.type != Token.Type.COLON) { error("Expected ':' after 'default'"); recoverTo(Token.Type.COLON, Token.Type.CASE, Token.Type.DEFAULT, Token.Type.RBRACE); }
                if (current.type == Token.Type.COLON) advance();
                AST.CaseClause dc = new AST.CaseClause(new AST.Expr("default"));
                while (current.type != Token.Type.CASE && current.type != Token.Type.DEFAULT && current.type != Token.Type.RBRACE && current.type != Token.Type.EOF) {
                    if (current.type == Token.Type.BREAK) { advance(); if (current.type == Token.Type.SEMICOLON) advance(); break; }
                    StringBuilder st = new StringBuilder();
                    while (current.type != Token.Type.SEMICOLON && current.type != Token.Type.CASE && current.type != Token.Type.DEFAULT && current.type != Token.Type.RBRACE && current.type != Token.Type.EOF) {
                        st.append(current.lexeme).append(' ');
                        advance();
                    }
                    if (current.type == Token.Type.SEMICOLON) advance();
                    String s = st.toString().trim();
                    if (!s.isEmpty()) dc.statements.add(s);
                }
                sw.defaultCase = dc;
            } else {
                // ignorer le jeton inconnu dans le corps du commutateur
                error("Unexpected token in switch body");
                advance();
            }
        }

        if (current.type == Token.Type.RBRACE) advance();
        else error("Unterminated switch body, expected '}'");

        return sw;
    }

    private void recoverTo(Token.Type... sync) {
        Set<Token.Type> syncset = new HashSet<>(Arrays.asList(sync));
        while (!syncset.contains(current.type) && current.type != Token.Type.EOF) advance();
    }

    public List<String> getErrors() { return errors; }
}