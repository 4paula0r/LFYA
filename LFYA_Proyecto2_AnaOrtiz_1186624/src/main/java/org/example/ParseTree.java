package org.example;

// Árbol + contadores simples
public class ParseTree {
    private final TreeNode root;
    public ParseTree(TreeNode root) { this.root = root; }
    public TreeNode getRoot() { return root; }

    public void print() {
        if (root != null) {
            System.out.println("\n=== ÁRBOL DE DERIVACIÓN ===");
            root.printTree("", true);
        }
    }

    public int countVariables() { return countId(root); }

    // Cuenta métodos definidos como: MemberDeclTail -> ( ParamList ) Block
    // (y también MethodDecl, si existe en el árbol)
    public int countFunctions() { return countMethods(root); }

    private int countMethods(TreeNode n) {
        if (n == null) return 0;
        int c = 0;
        if ("MethodDecl".equals(n.getSymbol())) c = 1;
        else if ("MemberDeclTail".equals(n.getSymbol())) {
            if (!n.getChildren().isEmpty() && "(".equals(n.getChildren().get(0).getSymbol())) c = 1;
        }
        for (TreeNode ch : n.getChildren()) c += countMethods(ch);
        return c;
    }

    private int countId(TreeNode n) {
        if (n == null) return 0;
        int c = (n.isTerminal() && "id".equals(n.getSymbol())) ? 1 : 0;
        for (TreeNode ch : n.getChildren()) c += countId(ch);
        return c;
    }
}
