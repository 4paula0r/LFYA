package org.example;

import java.util.*;

// Producción: A -> α
public class Production {
    public final String left;
    public final List<String> right;

    public Production(String left, String... right) {
        this.left = left;
        this.right = List.copyOf(Arrays.asList(right));
    }
    public Production(String left, List<String> right) {
        this.left = left;
        this.right = List.copyOf(right);
    }
    public boolean isEpsilon() { return right.size() == 1 && "ε".equals(right.get(0)); }
    @Override public String toString() { return left + " -> " + String.join(" ", right); }
}
