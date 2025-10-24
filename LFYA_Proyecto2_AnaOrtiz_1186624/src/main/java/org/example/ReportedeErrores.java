package org.example;

import java.io.*;
import java.util.*;

// Acumulador/Exportador de errores
public class ReportedeErrores {
    private final List<String> errors = new ArrayList<>();

    public void addError(String e) { errors.add(e); }
    public void mergeErrors(List<String> others) { errors.addAll(others); }
    public boolean hasErrors() { return !errors.isEmpty(); }
    public int getErrorCount() { return errors.size(); }
    public List<String> getErrors() { return List.copyOf(errors); }

    public void printErrors() {
        if (errors.isEmpty()) { System.out.println("No se encontraron errores."); return; }
        System.out.println("\n=== ERRORES ENCONTRADOS ===");
        for (int i = 0; i < errors.size(); i++) System.out.println((i+1)+". "+errors.get(i));
    }

    public void exportToFile(String filename) {
        try (PrintWriter w = new PrintWriter(new FileWriter(filename))) {
            w.println("=== REPORTE DE ERRORES ===\n");
            if (errors.isEmpty()) {
                w.println("No se encontraron errores léxicos ni sintácticos.");
                w.println("El programa es sintácticamente correcto.");
            } else {
                w.println("Total de errores encontrados: " + errors.size() + "\n");
                for (int i = 0; i < errors.size(); i++) w.println((i+1)+". "+errors.get(i));
            }
            w.println("\n=== FIN DEL REPORTE ===");
            System.out.println("Reporte de errores exportado a: " + filename);
        } catch (IOException e) {
            System.err.println("Error exportando reporte de errores: " + e.getMessage());
        }
    }
}
