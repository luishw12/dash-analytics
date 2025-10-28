package com.dash.dash_analitics.util;

import org.fusesource.jansi.Ansi;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Logger colorido para análise de skins
 */
@Component
public class AnsiLogger {
    
    private static final String HEADER_COLOR = Ansi.ansi().fgCyan().bold().toString();
    private static final String POSITIVE_COLOR = Ansi.ansi().fgGreen().toString();
    private static final String WARNING_COLOR = Ansi.ansi().fgYellow().toString();
    private static final String DANGER_COLOR = Ansi.ansi().fgRed().toString();
    private static final String RESET_COLOR = Ansi.ansi().reset().toString();
    private static final String BOLD_COLOR = Ansi.ansi().bold().toString();
    
    /**
     * Log do cabeçalho da skin
     */
    public void logSkinHeader(String skinName, String exterior) {
        String header = String.format("=== [%s | %s] %s", 
            skinName, exterior, "=".repeat(50 - skinName.length() - exterior.length() - 5));
        System.out.println(HEADER_COLOR + header + RESET_COLOR);
    }
    
    /**
     * Log de preço atual
     */
    public void logPrecoAtual(BigDecimal preco) {
        System.out.printf("  %sPreço Atual:%s        R$ %8.2f%n", 
            BOLD_COLOR, RESET_COLOR, preco);
    }
    
    /**
     * Log de preço sugerido
     */
    public void logPrecoSugerido(BigDecimal preco) {
        System.out.printf("  %sSugerido p/ venda:%s  R$ %8.2f%n", 
            BOLD_COLOR, RESET_COLOR, preco);
    }
    
    /**
     * Log de valor líquido
     */
    public void logValorLiquido(BigDecimal valor, double taxa) {
        System.out.printf("  %sValor Líquido(%.0f%%):%s R$ %8.2f%n", 
            BOLD_COLOR, taxa * 100, RESET_COLOR, valor);
    }
    
    /**
     * Log de margem
     */
    public void logMargem(BigDecimal margem, BigDecimal margemPct) {
        String color = margemPct.doubleValue() > 10 ? POSITIVE_COLOR : 
                      margemPct.doubleValue() > 5 ? WARNING_COLOR : DANGER_COLOR;
        System.out.printf("  %sMargem:%s             R$ %8.2f  (%s%.2f%%%s)%n", 
            BOLD_COLOR, RESET_COLOR, margem, color, margemPct, RESET_COLOR);
    }
    
    /**
     * Log de concorrentes
     */
    public void logConcorrentes(BigDecimal mediana, BigDecimal media, 
                               BigDecimal min, BigDecimal max) {
        System.out.printf("  %sConcorrentes (med/avg/min/max):%s %8.2f / %8.2f / %8.2f / %8.2f%n", 
            BOLD_COLOR, RESET_COLOR, mediana, media, min, max);
    }
    
    /**
     * Log de liquidez
     */
    public void logLiquidez(Integer vendas24h, Integer vendas7d, String tempoUltimaVenda) {
        String color = vendas24h > 10 ? POSITIVE_COLOR : 
                      vendas24h > 5 ? WARNING_COLOR : DANGER_COLOR;
        System.out.printf("  %sLiquidez:%s vendas_24h=%s%d%s, vendas_7d=%d, última_venda=%s%n", 
            BOLD_COLOR, RESET_COLOR, color, vendas24h, RESET_COLOR, vendas7d, tempoUltimaVenda);
    }
    
    /**
     * Log de volatilidade
     */
    public void logVolatilidade(BigDecimal volatilidade) {
        String color = volatilidade.doubleValue() < 0.5 ? POSITIVE_COLOR : 
                      volatilidade.doubleValue() < 1.0 ? WARNING_COLOR : DANGER_COLOR;
        System.out.printf("  %sVolatilidade(hist):%s %s%.2f%s%n", 
            BOLD_COLOR, RESET_COLOR, color, volatilidade, RESET_COLOR);
    }
    
    /**
     * Log do score
     */
    public void logScore(Integer score) {
        String color = score > 80 ? POSITIVE_COLOR : 
                      score > 60 ? WARNING_COLOR : DANGER_COLOR;
        String status = score > 80 ? "BOA OPORTUNIDADE" : 
                       score > 60 ? "OPORTUNIDADE MODERADA" : "RISCO ALTO";
        System.out.printf("  %sSCORE: %s%d/100%s  << %s%s%s >>%n", 
            BOLD_COLOR, color, score, RESET_COLOR, color, status, RESET_COLOR);
    }
    
    /**
     * Log de observações
     */
    public void logObservacoes(List<String> observacoes) {
        if (observacoes != null && !observacoes.isEmpty()) {
            System.out.printf("  %sObservações:%s%n", BOLD_COLOR, RESET_COLOR);
            for (String obs : observacoes) {
                System.out.printf("    - %s%n", obs);
            }
        }
    }
    
    /**
     * Log do rodapé
     */
    public void logFooter() {
        System.out.println("  " + "─".repeat(70));
    }
    
    /**
     * Log de resumo geral
     */
    public void logResumoGeral(int total, BigDecimal mediaScore, int boasOportunidades) {
        System.out.println("\n" + HEADER_COLOR + "=== RESUMO GERAL ===" + RESET_COLOR);
        System.out.printf("Total analisadas: %d%n", total);
        System.out.printf("Média de score: %.1f%n", mediaScore);
        System.out.printf("Boas oportunidades (score > 80): %d%n", boasOportunidades);
    }
    
    /**
     * Log de erro
     */
    public void logErro(String mensagem) {
        System.out.println(DANGER_COLOR + "ERRO: " + mensagem + RESET_COLOR);
    }
    
    /**
     * Log de aviso
     */
    public void logAviso(String mensagem) {
        System.out.println(WARNING_COLOR + "AVISO: " + mensagem + RESET_COLOR);
    }
    
    // Métodos estáticos para o sistema de análise agendada
    public static void logInfo(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Ansi.ansi().fgCyan() + "[" + timestamp + "] " + Ansi.ansi().fgBrightCyan() + "[INFO] " + Ansi.ansi().reset() + message);
    }
    
    public static void logSuccess(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Ansi.ansi().fgGreen() + "[" + timestamp + "] " + Ansi.ansi().fgBrightGreen().bold() + "[SUCCESS] " + Ansi.ansi().reset() + message);
    }
    
    public static void logWarning(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Ansi.ansi().fgYellow() + "[" + timestamp + "] " + Ansi.ansi().fgBrightYellow().bold() + "[WARNING] " + Ansi.ansi().reset() + message);
    }
    
    public static void logError(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Ansi.ansi().fgRed() + "[" + timestamp + "] " + Ansi.ansi().fgBrightRed().bold() + "[ERROR] " + Ansi.ansi().reset() + message);
    }
    
    public static void logDebug(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Ansi.ansi().fgMagenta() + "[" + timestamp + "] " + Ansi.ansi().fgBrightMagenta() + "[DEBUG] " + Ansi.ansi().reset() + message);
    }
    
    public static void logAnalysis(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Ansi.ansi().fgBlue() + "[" + timestamp + "] " + Ansi.ansi().fgBrightBlue().bold() + "[ANALYSIS] " + Ansi.ansi().reset() + message);
    }
    
    public static void logPrice(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Ansi.ansi().fgGreen() + "[" + timestamp + "] " + Ansi.ansi().fgBrightGreen() + "[PRICE] " + Ansi.ansi().reset() + message);
    }
    
    public static void logML(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Ansi.ansi().fgMagenta() + "[" + timestamp + "] " + Ansi.ansi().fgBrightMagenta().bold() + "[ML] " + Ansi.ansi().reset() + message);
    }
    
    public static void logTrade(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Ansi.ansi().fgYellow() + "[" + timestamp + "] " + Ansi.ansi().fgBrightYellow() + "[TRADE] " + Ansi.ansi().reset() + message);
    }
    
    public static void logSeparator(String character, int length) {
        System.out.println(Ansi.ansi().fg(Ansi.Color.WHITE) + character.repeat(length) + Ansi.ansi().reset());
    }
    
    public static void logHeader(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println("\n" + Ansi.ansi().fg(Ansi.Color.WHITE).bold() + "[" + timestamp + "] " + message + Ansi.ansi().reset());
        logSeparator("=", message.length() + 20);
    }
    
    public static void logSubHeader(String message) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println("\n" + Ansi.ansi().fgBrightCyan() + "[" + timestamp + "] " + message + Ansi.ansi().reset());
        logSeparator("-", message.length() + 20);
    }
}

