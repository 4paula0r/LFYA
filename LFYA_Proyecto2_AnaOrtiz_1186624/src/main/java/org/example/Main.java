package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

// Orquesta: leer → lex → FIRST/FOLLOW → tabla → parse → exportar
public class Main {
    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("  ANALIZADOR SINTÁCTICO PARA JAVA");
        System.out.println("====================================\n");

        String inputFile = (args != null && args.length > 0) ? args[0] : "programa.txt";
        String errorsFile = "errores.txt";
        String tableFile  = "tabla_transicion.txt";
        String treeFile   = "arbol.dot";
        String astFile    = "ast.dot";

        try {
            System.out.println("Leyendo archivo de entrada: " + inputFile);
            String source = readFlexible(inputFile);

            // LÉXICO
            System.out.println("\n--- FASE 1: ANÁLISIS LÉXICO ---");
            Lexer lexer = new Lexer(source);
            List<Token> tokens = lexer.tokenize();
            lexer.printTokens();

            // GRAMÁTICA / FIRST-FOLLOW / TABLA
            System.out.println("\n--- FASE 2: INICIALIZACIÓN DE GRAMÁTICA ---");
            Gramatica g = new Gramatica();
            g.printGrammar();

            System.out.println("\n--- FASE 3: CONJUNTOS FIRST/FOLLOW ---");
            AnalizadorGramatico ag = new AnalizadorGramatico(g);
            ag.printSets();

            System.out.println("\n--- FASE 4: TABLA LL(1) ---");
            TablaLL1 t = new TablaLL1(g, ag);
            t.printTable();
            if (t.hasConflicts()) {
                System.out.println("\nADVERTENCIA: La gramática NO es LL(1). Conflictos:");
                t.getConflicts().forEach(System.out::println);
            } else System.out.println("\n✓ La gramática es LL(1) válida");

            // PARSER
            System.out.println("\n--- FASE 5: PARSEO ---");
            Parser p = new Parser(g, t, tokens);
            ParseTree tree = p.parse();
            tree.print();

            // ESTADÍSTICAS
            System.out.println("\n--- ESTADÍSTICAS ---");
            System.out.println("Total de líneas procesadas: " + countLines(source));
            System.out.println("Total de tokens: " + (tokens.size() - 1));
            System.out.println("Variables detectadas: " + tree.countVariables());
            System.out.println("Funciones detectadas: " + tree.countFunctions());
            System.out.println("Operadores detectados: " + lexer.getOperatorCount()); // NUEVO
            System.out.println("Símbolos detectados: " + lexer.getSymbolCount());     // NUEVO

            // ERRORES + EXPORTS
            ReportedeErrores er = p.getErrorReporter();
            er.mergeErrors(lexer.getErrors());
            er.printErrors();

            System.out.println("\n--- FASE 6: EXPORTACIÓN ---");
            er.exportToFile(errorsFile);
            t.exportToFile(tableFile);
            GeneradorDot ex = new GeneradorDot();
            ex.exportTree(tree, treeFile);
            ex.exportAST(tree, astFile);

            System.out.println("\n====================================");
            System.out.println("  ANÁLISIS COMPLETADO");
            System.out.println("====================================");
            System.out.println("Archivos generados:\n  - " + errorsFile + "\n  - " + tableFile + "\n  - " + treeFile + "\n  - " + astFile);
            System.out.println("\nPara visualizar:\n  dot -Tpng " + treeFile + " -o arbol.png\n  dot -Tpng " + astFile + " -o ast.png");

            if (!p.hasErrors() && lexer.getErrors().isEmpty()) System.out.println("\n✓ El programa es sintácticamente correcto");
            else System.out.println("\n⚠️  Se encontraron errores. Revise " + errorsFile);

        } catch (NoSuchFileException e) {
            System.err.println("Error: no se encontró '" + e.getFile() + "'\nWorking dir: " + System.getProperty("user.dir"));
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error de E/S: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static String readFlexible(String pathOrResource) throws IOException {
        Path p = Paths.get(pathOrResource);
        if (Files.exists(p)) return Files.readString(p, StandardCharsets.UTF_8);
        try (var in = Main.class.getClassLoader().getResourceAsStream(pathOrResource)) {
            if (in == null) throw new NoSuchFileException(pathOrResource);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
    private static int countLines(String text) { return text.isEmpty()?0:text.split("\n",-1).length; }
}
