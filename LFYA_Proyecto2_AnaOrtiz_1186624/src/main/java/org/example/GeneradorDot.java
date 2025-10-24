package org.example;

import java.io.*;

// Exporta ParseTree/AST a Graphviz DOT
public class GeneradorDot {
    private int id = 0;

    public void exportTree(ParseTree tree, String file) {
        try (PrintWriter w = new PrintWriter(new FileWriter(file))) {
            w.println("digraph ParseTree {");
            w.println("  node [shape=box, fontname=\"Arial\"];");
            w.println("  edge [fontname=\"Arial\"];");
            w.println();
            id = 0;
            if (tree.getRoot() != null) emitNode(tree.getRoot(), w);
            w.println("}");
            System.out.println("Árbol exportado a: " + file);
        } catch (IOException e) { System.err.println("Error exportando árbol: " + e.getMessage()); }
    }

    private int emitNode(TreeNode n, PrintWriter w) {
        int me = id++;
        String label = esc(n.getSymbol());
        if (n.isTerminal()) {
            if (n.isEpsilon()) w.println("  node"+me+" [label=\""+label+"\", shape=circle, style=dashed];");
            else w.println("  node"+me+" [label=\""+label+"\", shape=ellipse, style=filled, fillcolor=lightblue];");
        } else w.println("  node"+me+" [label=\""+label+"\", style=filled, fillcolor=lightgreen];");
        for (TreeNode ch : n.getChildren()) {
            int c = emitNode(ch, w);
            w.println("  node"+me+" -> node"+c+";");
        }
        return me;
    }

    private String esc(String s){ return s.replace("\"","\\\"").replace("\n","\\n").replace("\t","\\t"); }

    public void exportAST(ParseTree tree, String file) {
        try (PrintWriter w = new PrintWriter(new FileWriter(file))) {
            w.println("digraph AST {");
            w.println("  node [shape=box, fontname=\"Arial\"];");
            w.println("  edge [fontname=\"Arial\"];");
            w.println();
            id = 0;
            if (tree.getRoot() != null) emitAst(tree.getRoot(), w);
            w.println("}");
            System.out.println("AST exportado a: " + file);
        } catch (IOException e) { System.err.println("Error exportando AST: " + e.getMessage()); }
    }

    private int emitAst(TreeNode n, PrintWriter w) {
        if (skip(n)) {
            if (!n.getChildren().isEmpty()) return emitAst(n.getChildren().get(0), w);
        }
        int me = id++;
        String label = esc(n.getSymbol());
        if (n.isTerminal()) w.println("  node"+me+" [label=\""+label+"\", shape=ellipse, style=filled, fillcolor=lightyellow];");
        else w.println("  node"+me+" [label=\""+label+"\", style=filled, fillcolor=lightcoral];");
        for (TreeNode ch : n.getChildren()) {
            if (!ch.isEpsilon()) {
                int c = emitAst(ch, w);
                w.println("  node"+me+" -> node"+c+";");
            }
        }
        return me;
    }

    private boolean skip(TreeNode n) {
        String s = n.getSymbol();
        return s.endsWith("P") || s.equals("MemberList") || s.equals("StmtList") || s.equals("ParamRest") || s.equals("ArgRest");
    }
}
