package org.example;

import java.util.*;

// Nodo del árbol de derivación
public class TreeNode {
    private final String symbol;
    private final boolean terminal;
    private final List<TreeNode> children = new ArrayList<>();
    private final Token token; // opcional

    public TreeNode(String symbol, boolean terminal) {
        this.symbol = symbol; this.terminal = terminal; this.token = null;
    }
    public TreeNode(Token token) { // terminal con token
        this.symbol = token.value; this.terminal = true; this.token = token;
    }

    public void addChild(TreeNode child) { children.add(child); }
    public String getSymbol() { return symbol; }
    public boolean isTerminal() { return terminal; }
    public boolean isEpsilon() { return "ε".equals(symbol); }
    public List<TreeNode> getChildren() { return Collections.unmodifiableList(children); }
    public Token getToken() { return token; }

    public void printTree(String prefix, boolean isTail) {
        System.out.println(prefix + (isTail ? "└── " : "├── ") + symbol);
        for (int i = 0; i < children.size(); i++) {
            children.get(i).printTree(prefix + (isTail ? "    " : "│   "), i == children.size()-1);
        }
    }
}
