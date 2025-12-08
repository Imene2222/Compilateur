package parser;

import java.util.*;

public class AST {
    public static class Program {
        public final List<SwitchStmt> switches=new ArrayList<>();
        public void add(SwitchStmt s){ switches.add(s); }
    }

    public static class SwitchStmt {
        public final Expr expr;
        public final List<CaseClause> cases=new ArrayList<>();
        public CaseClause defaultCase=null;
        public SwitchStmt(Expr e){ this.expr=e; }
    }

    public static class CaseClause {
        public final Expr value;
        public final List<String> statements=new ArrayList<>();
        public CaseClause(Expr v){ this.value=v; }
    }

    public static class Expr {
        public final String repr;
        public Expr(String r){ this.repr=r; }
        public String toString(){ return repr; }
    }
}
