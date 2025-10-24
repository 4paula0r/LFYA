package org.example;

import java.io.*;
import java.util.*;

// Tabla LL(1)
public class TablaLL1 {
    private final Gramatica grammar;
    private final AnalizadorGramatico ag;
    private final Map<String, Map<String, Production>> table = new HashMap<>();
    private final List<String> conflicts = new ArrayList<>();

    public TablaLL1(Gramatica grammar, AnalizadorGramatico ag) {
        this.grammar = grammar; this.ag = ag;
        for (String nt : grammar.getNonTerminals()) table.put(nt, new HashMap<>());
        build();
    }

    private void build() {
        for (Production p : grammar.getProductions()) {
            Set<String> f = firstOfSeq(p.right);
            for (String t : f) if (!"ε".equals(t)) put(p.left, t, p);
            if (f.contains("ε")) for (String t : ag.getFollow(p.left)) put(p.left, t, p);
        }
    }

    private Set<String> firstOfSeq(List<String> seq) {
        Set<String> out = new HashSet<>();
        for (int i = 0; i < seq.size(); i++) {
            String s = seq.get(i);
            if ("ε".equals(s)) { out.add("ε"); break; }
            if (grammar.isTerminal(s)) { out.add(s); break; }
            Set<String> fs = ag.getFirst(s);
            boolean eps = fs.contains("ε");
            for (String x : fs) if (!"ε".equals(x)) out.add(x);
            if (!eps) break;
            if (i == seq.size()-1 && eps) out.add("ε");
        }
        return out;
    }

    private void put(String nt, String t, Production p) {
        Map<String, Production> row = table.get(nt);
        if (row.containsKey(t))
            conflicts.add("CONFLICTO en tabla[" + nt + ", " + t + "]:\n  " + row.get(t) + "\n  " + p);
        else row.put(t, p);
    }

    public Production getProduction(String nt, String t) { return table.getOrDefault(nt, Map.of()).get(t); }
    public boolean hasConflicts() { return !conflicts.isEmpty(); }
    public List<String> getConflicts() { return List.copyOf(conflicts); }

    public void printTable() {
        System.out.println("\n=== TABLA LL(1) ===");
        if (hasConflicts()) { System.out.println("ADVERTENCIA: La gramática tiene conflictos y NO es LL(1):"); conflicts.forEach(System.out::println); System.out.println(); }
        List<String> terms = new ArrayList<>(grammar.getTerminals()); Collections.sort(terms);
        System.out.printf("%-15s", ""); for (String t : terms) System.out.printf("%-30s", t); System.out.println();
        System.out.println("-".repeat(15 + terms.size()*30));
        List<String> nts = new ArrayList<>(grammar.getNonTerminals()); Collections.sort(nts);
        for (String nt : nts) {
            System.out.printf("%-15s", nt);
            for (String t : terms) {
                Production p = getProduction(nt, t);
                System.out.printf("%-30s", p != null ? p.toString() : "");
            }
            System.out.println();
        }
    }

    public void exportToFile(String filename) {
        try (PrintWriter w = new PrintWriter(new FileWriter(filename))) {
            w.println("=== TABLA DE TRANSICIÓN LL(1) ===\n");
            if (hasConflicts()) { w.println("ADVERTENCIA: La gramática tiene conflictos:"); for (String c : conflicts) w.println(c); w.println(); }
            List<String> terms = new ArrayList<>(grammar.getTerminals()); Collections.sort(terms);
            w.printf("%-15s", ""); for (String t : terms) w.printf("%-35s", t); w.println();
            w.println("-".repeat(15 + terms.size()*35));
            List<String> nts = new ArrayList<>(grammar.getNonTerminals()); Collections.sort(nts);
            for (String nt : nts) {
                w.printf("%-15s", nt);
                for (String t : terms) {
                    Production p = getProduction(nt, t);
                    w.printf("%-35s", p != null ? p.toString() : "");
                }
                w.println();
            }
            w.println("\n=== FIN DE LA TABLA ===");
            System.out.println("Tabla exportada a: " + filename);
        } catch (IOException e) { System.err.println("Error exportando tabla: " + e.getMessage()); }
    }
}
