package org.example;

import java.util.*;

// Analizador léxico con contadores de operadores y símbolos
public class Lexer {
    private final String input;
    private int pos = 0, line = 1, column = 1;
    private final List<Token> tokens = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();

    private static final Set<String> KEYWORDS = Set.of("class","int","void","return");

    // NUEVO: contadores requeridos
    private int operatorCount = 0;  // ARITOP, RELOP, ASSIGN (incluye "==")
    private int symbolCount   = 0;  // (), {}, ;, ,

    public Lexer(String input) { this.input = input; }

    public List<Token> tokenize() {
        while (pos < input.length()) {
            char c = peek();
            if (Character.isWhitespace(c)) { skipWS(); continue; }
            if (c=='/' && peek2()=='/') { skipLine(); continue; }
            if (c=='/' && peek2()=='*') { skipBlock(); continue; }
            if (Character.isLetter(c) || c=='_') { readIdOrKw(); continue; }
            if (Character.isDigit(c)) { readNumber(); continue; }
            if (isOpOrSym(c)) { readOpOrSym(); continue; }
            errors.add(String.format("Error léxico en línea %d, columna %d: carácter ilegal '%c'", line, column, c));
            advance();
        }
        tokens.add(new Token("EOF", "$", line, column));
        return tokens;
    }

    private void readIdOrKw() {
        int sl=line, sc=column; StringBuilder sb=new StringBuilder();
        while (pos<input.length() && (Character.isLetterOrDigit(peek()) || peek()=='_')) { sb.append(peek()); advance(); }
        String v = sb.toString();
        tokens.add(new Token(KEYWORDS.contains(v) ? "KEYWORD" : "IDENTIFIER", v, sl, sc));
    }

    private void readNumber() {
        int sl=line, sc=column; StringBuilder sb=new StringBuilder();
        while (pos<input.length() && Character.isDigit(peek())) { sb.append(peek()); advance(); }
        tokens.add(new Token("NUMBER", sb.toString(), sl, sc));
    }

    private void readOpOrSym() {
        int sl=line, sc=column; char cur=peek();

        // operador doble "=="
        if (pos+1<input.length() && cur=='=' && peek2()=='=') {
            tokens.add(new Token("RELOP", "==", sl, sc));
            operatorCount++;
            advance(); advance(); return;
        }

        String v = String.valueOf(cur); String t;
        switch (cur) {
            case '+': case '-': case '*': case '/': t="ARITOP"; operatorCount++; break;
            case '<': case '>': t="RELOP"; operatorCount++; break;
            case '=': t="ASSIGN"; operatorCount++; break;
            case '(': case ')': case '{': case '}': case ';': case ',': t="SYMBOL"; symbolCount++; break;
            default: t="UNKNOWN";
        }
        tokens.add(new Token(t, v, sl, sc));
        advance();
    }

    private boolean isOpOrSym(char c){ return "+-*/=<>(){}[];,".indexOf(c)!=-1; }
    private char peek(){ return pos>=input.length()?'\0':input.charAt(pos); }
    private char peek2(){ return pos+1>=input.length()?'\0':input.charAt(pos+1); }
    private void advance(){ if (pos<input.length()){ if (input.charAt(pos)=='\n'){ line++; column=1; } else column++; pos++; } }
    private void skipWS(){ while (pos<input.length() && Character.isWhitespace(peek())) advance(); }
    private void skipLine(){ advance(); advance(); while (pos<input.length() && peek()!='\n') advance(); }
    private void skipBlock(){ advance(); advance(); while (pos<input.length()-1){ if (peek()=='*'&&peek2()=='/'){ advance(); advance(); break; } advance(); } }

    public List<String> getErrors(){ return List.copyOf(errors); }
    public int getOperatorCount() { return operatorCount; }  // NUEVO
    public int getSymbolCount()   { return symbolCount; }    // NUEVO

    public void printTokens(){
        System.out.println("=== TOKENS ===");
        for (Token t: tokens) System.out.println(t);
        System.out.println("\nTotal de líneas procesadas: " + line);
    }
}
