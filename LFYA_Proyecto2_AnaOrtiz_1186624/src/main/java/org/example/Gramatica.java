package org.example;

import java.util.*;

// Gramática factorizada (LL(1)) + llamada como factor: id FactorTail | number | ( Expr )
public class Gramatica {
    private final List<Production> productions = new ArrayList<>();
    private final Set<String> terminals = new HashSet<>();
    private final Set<String> nonTerminals = new HashSet<>();
    private String startSymbol;

    public Gramatica() { initialize(); }

    private void add(String left, String... right) { productions.add(new Production(left, right)); }

    private void initialize() {
        startSymbol = "Prog";

        // Programa y clase
        add("Prog", "ClassDecl");
        add("ClassDecl", "class", "id", "{", "MemberList", "}");

        // Miembros de clase (factorizado)
        add("MemberList", "Member", "MemberList");  add("MemberList", "ε");
        add("Member", "Type", "id", "MemberDeclTail");
        add("MemberDeclTail", "(", "ParamList", ")", "Block"); // método
        add("MemberDeclTail", ";");                              // variable

        // Declaraciones / bloque
        add("VarDecl", "Type", "id", ";");
        add("MethodDecl", "Type", "id", "(", "ParamList", ")", "Block"); // opcional
        add("Block", "{", "StmtList", "}");

        // Parámetros y argumentos
        add("ParamList", "Param", "ParamRest");  add("ParamList", "ε");
        add("ParamRest", ",", "Param", "ParamRest");  add("ParamRest", "ε");
        add("Param", "Type", "id");

        add("ArgList", "Expr", "ArgRest");  add("ArgList", "ε");
        add("ArgRest", ",", "Expr", "ArgRest");  add("ArgRest", "ε");

        // Sentencias (id-inicial y return;)
        add("StmtList", "Stmt", "StmtList");  add("StmtList", "ε");
        add("Stmt", "VarDecl");
        add("Stmt", "return", "StmtReturnTail");
        add("Stmt", "id", "StmtIdTail");
        add("StmtReturnTail", "Expr", ";");   add("StmtReturnTail", ";");
        add("StmtIdTail", "=", "Expr", ";");  // asignación
        add("StmtIdTail", "(", "ArgList", ")", ";"); // llamada

        // Expresiones
        add("Expr", "Term", "ExprP");
        add("ExprP", "+", "Term", "ExprP"); add("ExprP", "-", "Term", "ExprP"); add("ExprP", "ε");
        add("Term", "Factor", "TermP");
        add("TermP", "*", "Factor", "TermP"); add("TermP", "/", "Factor", "TermP"); add("TermP", "ε");

        // *** CAMBIO: llamada como factor (LL(1) seguro) ***
        add("Factor", "id", "FactorTail");
        add("Factor", "number");
        add("Factor", "(", "Expr", ")");
        add("FactorTail", "(", "ArgList", ")"); // id(...)
        add("FactorTail", "ε");                  // id solo

        // Tipos
        add("Type", "int"); add("Type", "void");

        // Terminales / no terminales
        for (Production p : productions) nonTerminals.add(p.left);
        for (Production p : productions)
            for (String s : p.right)
                if (!"ε".equals(s) && !nonTerminals.contains(s)) terminals.add(s);
        terminals.add("$");
    }

    public List<Production> getProductions() { return List.copyOf(productions); }
    public Set<String> getTerminals() { return Set.copyOf(terminals); }
    public Set<String> getNonTerminals() { return Set.copyOf(nonTerminals); }
    public String getStartSymbol() { return startSymbol; }
    public boolean isTerminal(String s) { return terminals.contains(s); }
    public boolean isNonTerminal(String s) { return nonTerminals.contains(s); }

    public void printGrammar() {
        System.out.println("=== GRAMÁTICA ===");
        System.out.println("Símbolo inicial: " + startSymbol + "\n\nProducciones:");
        for (int i = 0; i < productions.size(); i++) System.out.println(i + ": " + productions.get(i));
        System.out.println("\nTerminales: " + terminals);
        System.out.println("No terminales: " + nonTerminals);
    }
}
