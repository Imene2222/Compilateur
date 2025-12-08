import lexer.Lexer;
import lexer.Token;
import parser.Parser;
import parser.AST;

import java.nio.file.*;
import java.io.*;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java -cp out/production/mini-compiler-js-switchcase Main <source.js>");
            return;
        }
        String src = new String(Files.readAllBytes(Paths.get(args[0])));
        Lexer lexer = new Lexer(src);

        System.out.println("--- Tokens ---");
        Token t;
        do {
            t = lexer.nextToken();
            System.out.println(t);
        } while (t.type != Token.Type.EOF);

        lexer = new Lexer(src);
        Parser parser = new Parser(lexer);
        AST.Program prog = parser.parseProgram();

        System.out.println("\n--- Résultats de l'analyse ---");
        if (!parser.getErrors().isEmpty()) {
            System.out.println("Erreurs détectées:");
            for (String e : parser.getErrors()) System.out.println("  " + e);
        } else {
            System.out.println("Aucune erreur — analyse réussie");
        }

        for (AST.SwitchStmt s : prog.switches) {
            System.out.println("\nSwitch on: " + s.expr);
            for (AST.CaseClause c : s.cases) {
                System.out.println("  Case: " + c.value + " -> statements: " + c.statements);
            }
            if (s.defaultCase != null) System.out.println("  Default -> statements: " + s.defaultCase.statements);
        }
    }
}