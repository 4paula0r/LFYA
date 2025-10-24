package org.example;

import java.util.*;

// FIRST y FOLLOW
public class AnalizadorGramatico {
    private final Gramatica grammar;
    private final Map<String, Set<String>> first = new HashMap<>();
    private final Map<String, Set<String>> follow = new HashMap<>();

    public AnalizadorGramatico(Gramatica grammar) {
        this.grammar = grammar;
        for (String nt : grammar.getNonTerminals()) { first.put(nt, new HashSet<>()); follow.put(nt, new HashSet<>()); }
        computeFirst(); computeFollow();
    }

    private void computeFirst() {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Production p : grammar.getProductions()) {
                Set<String> before = new HashSet<>(first.get(p.left));
                if (p.isEpsilon()) first.get(p.left).add("ε");
                else first.get(p.left).addAll(firstOfSeq(p.right));
                if (!before.equals(first.get(p.left))) changed = true;
            }
        }
    }

    private Set<String> firstOfSeq(List<String> seq) {
        Set<String> out = new HashSet<>();
        for (int i = 0; i < seq.size(); i++) {
            String s = seq.get(i);
            if ("ε".equals(s)) { out.add("ε"); break; }
            if (grammar.isTerminal(s)) { out.add(s); break; }
            Set<String> fs = new HashSet<>(getFirst(s));
            boolean eps = fs.remove("ε");
            out.addAll(fs);
            if (!eps) break;
            if (i == seq.size()-1 && eps) out.add("ε");
        }
        return out;
    }

    private void computeFollow() {
        follow.get(grammar.getStartSymbol()).add("$");
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Production p : grammar.getProductions()) {
                List<String> beta = p.right;
                for (int i = 0; i < beta.size(); i++) {
                    String B = beta.get(i);
                    if (!grammar.isNonTerminal(B)) continue;
                    Set<String> before = new HashSet<>(follow.get(B));
                    List<String> rest = beta.subList(i+1, beta.size());
                    if (rest.isEmpty()) follow.get(B).addAll(follow.get(p.left));
                    else {
                        Set<String> f = firstOfSeq(rest);
                        boolean eps = f.remove("ε");
                        follow.get(B).addAll(f);
                        if (eps) follow.get(B).addAll(follow.get(p.left));
                    }
                    if (!before.equals(follow.get(B))) changed = true;
                }
            }
        }
    }

    public Set<String> getFirst(String sym) {
        return grammar.isTerminal(sym) ? Set.of(sym) : Set.copyOf(first.getOrDefault(sym, Set.of()));
    }
    public Set<String> getFollow(String sym) { return Set.copyOf(follow.getOrDefault(sym, Set.of())); }

    public void printSets() {
        System.out.println("\n=== CONJUNTOS FIRST ===");
        for (String nt : grammar.getNonTerminals()) System.out.println("FIRST(" + nt + ") = " + first.get(nt));
        System.out.println("\n=== CONJUNTOS FOLLOW ===");
        for (String nt : grammar.getNonTerminals()) System.out.println("FOLLOW(" + nt + ") = " + follow.get(nt));
    }
}
