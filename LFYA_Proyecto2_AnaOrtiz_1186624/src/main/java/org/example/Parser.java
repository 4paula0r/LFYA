package org.example;

import java.util.*;

// Parser LL(1) no recursivo con sugerencias de inserción mínima
public class Parser {
    private final Gramatica grammar;
    private final TablaLL1 table;
    private final List<Token> tokens;
    private int cur = 0;
    private final ReportedeErrores errs = new ReportedeErrores();
    private final Deque<TreeNode> stack = new ArrayDeque<>();
    private TreeNode root;

    public Parser(Gramatica g, TablaLL1 t, List<Token> tokens) {
        this.grammar = g; this.table = t; this.tokens = tokens;
    }

    public ParseTree parse() {
        System.out.println("\n=== INICIANDO ANÁLISIS SINTÁCTICO ===");
        stack.push(new TreeNode("$", true));
        root = new TreeNode(grammar.getStartSymbol(), false);
        stack.push(root);

        while (!stack.isEmpty()) {
            TreeNode top = stack.peek();
            Token tk = current();
            String X = top.getSymbol();
            String a = map(tk);

            System.out.printf("Stack top: %s, Input: %s (%s)\n", X, a, tk.value);

            if (grammar.isTerminal(X) || "$".equals(X)) {
                if (X.equals(a)) { stack.pop(); if (!"$".equals(X)) advance(); }
                else {
                    // Sugerencia simple: "insertar" el símbolo esperado antes del actual
                    errs.addError(String.format(
                            "Error sintáctico en línea %d, columna %d: Se esperaba '%s' pero se encontró '%s'. Sugerencia: insertar '%s' antes de '%s'.",
                            tk.line, tk.column, X, tk.value, X, tk.value
                    ));
                    advance(); // estrategia de recuperación: descartar token actual
                }
            } else if (grammar.isNonTerminal(X)) {
                Production p = table.getProduction(X, a);
                if (p != null) {
                    stack.pop();
                    System.out.println("  Aplicando: " + p);
                    if (p.isEpsilon()) top.addChild(new TreeNode("ε", true));
                    else {
                        List<TreeNode> kids = new ArrayList<>();
                        List<String> rhs = p.right;
                        for (int i = rhs.size()-1; i >= 0; i--) {
                            String s = rhs.get(i);
                            TreeNode ch = new TreeNode(s, grammar.isTerminal(s));
                            kids.add(0, ch);
                            stack.push(ch);
                        }
                        for (TreeNode ch : kids) top.addChild(ch);
                    }
                } else {
                    errs.addError(String.format(
                            "Error sintáctico en línea %d, columna %d: No hay producción para [%s, %s]. Token inesperado: '%s'",
                            tk.line, tk.column, X, a, tk.value
                    ));
                    stack.pop(); // pop no terminal
                }
            } else stack.pop();

            if (cur > tokens.size() + 100) { errs.addError("Bucle infinito detectado."); break; }
        }

        System.out.println("=== ANÁLISIS COMPLETADO ===\n");
        System.out.println(errs.hasErrors() ? ("Se encontraron " + errs.getErrorCount() + " errores sintácticos.")
                : "Análisis sintáctico exitoso. No se encontraron errores.");
        return new ParseTree(root);
    }

    private Token current() { return cur < tokens.size() ? tokens.get(cur) : tokens.get(tokens.size()-1); }
    private void advance() { if (cur < tokens.size()-1) cur++; }
    private String map(Token t) {
        return switch (t.type) {
            case "KEYWORD", "SYMBOL", "ARITOP", "RELOP" -> t.value;
            case "IDENTIFIER" -> "id";
            case "NUMBER" -> "number";
            case "EOF" -> "$";
            default -> t.value;
        };
    }

    public ReportedeErrores getErrorReporter(){ return errs; }
    public boolean hasErrors(){ return errs.hasErrors(); }
}
