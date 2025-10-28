package com.dash.dash_analitics.service;

import com.dash.dash_analitics.dto.ItemDTO;
import com.dash.dash_analitics.dto.TradeRecordResponseDTO;
import com.dash.dash_analitics.model.Features;
import com.dash.dash_analitics.model.SkinRaw;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Extrator de features para ML
 */
@Service
@RequiredArgsConstructor
public class FeatureExtractor {
    
    /**
     * Extrai features de uma skin
     */
    public Features extract(SkinRaw skinRaw) {
        Features.FeaturesBuilder builder = Features.builder();
        
        // Dados básicos
        builder.skinNameEn(skinRaw.getSkinNameEn())
               .precoAtual(skinRaw.getPrecoAtual())
               .precoSteam(skinRaw.getPrecoSteam())
               .exterior(skinRaw.getExterior())
               .weapon(skinRaw.getWeapon())
               .rarity(skinRaw.getRarity())
               .itemType(skinRaw.getItemType());
        
        // Features de concorrentes
        extractCompetitorFeatures(skinRaw.getPrecosConcorrentes(), builder);
        
        // Features de histórico
        extractHistoricalFeatures(skinRaw.getHistoricoPrecos(), builder);
        
        // Features de liquidez
        extractLiquidityFeatures(skinRaw, builder);
        
        // Features de volatilidade
        extractVolatilityFeatures(skinRaw.getHistoricoPrecos(), builder);
        
        // Features de tempo
        extractTimeFeatures(skinRaw, builder);
        
        return builder.build();
    }
    
    /**
     * Extrai features dos concorrentes
     */
    private void extractCompetitorFeatures(List<BigDecimal> precosConcorrentes, Features.FeaturesBuilder builder) {
        if (precosConcorrentes == null || precosConcorrentes.isEmpty()) {
            builder.medianaConcorrentes(BigDecimal.ZERO)
                   .mediaConcorrentes(BigDecimal.ZERO)
                   .minConcorrentes(BigDecimal.ZERO)
                   .maxConcorrentes(BigDecimal.ZERO)
                   .spreadConcorrentes(BigDecimal.ZERO)
                   .stdConcorrentes(BigDecimal.ZERO);
            return;
        }
        
        List<BigDecimal> sorted = precosConcorrentes.stream()
                .sorted()
                .collect(Collectors.toList());
        
        // Mediana
        BigDecimal mediana = calculateMedian(sorted);
        builder.medianaConcorrentes(mediana);
        
        // Média
        BigDecimal media = precosConcorrentes.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(precosConcorrentes.size()), 2, RoundingMode.HALF_UP);
        builder.mediaConcorrentes(media);
        
        // Min/Max
        BigDecimal min = sorted.get(0);
        BigDecimal max = sorted.get(sorted.size() - 1);
        builder.minConcorrentes(min).maxConcorrentes(max);
        
        // Spread
        BigDecimal spread = max.subtract(min);
        builder.spreadConcorrentes(spread);
        
        // Desvio padrão
        BigDecimal std = calculateStandardDeviation(precosConcorrentes, media);
        builder.stdConcorrentes(std);
    }
    
    /**
     * Extrai features do histórico
     */
    private void extractHistoricalFeatures(List<BigDecimal> historicoPrecos, Features.FeaturesBuilder builder) {
        if (historicoPrecos == null || historicoPrecos.isEmpty()) {
            builder.medianaHistorico(BigDecimal.ZERO)
                   .mediaHistorico(BigDecimal.ZERO)
                   .minHistorico(BigDecimal.ZERO)
                   .maxHistorico(BigDecimal.ZERO)
                   .stdHistorico(BigDecimal.ZERO)
                   .volatilidadeHistorico(BigDecimal.ZERO);
            return;
        }
        
        List<BigDecimal> sorted = historicoPrecos.stream()
                .sorted()
                .collect(Collectors.toList());
        
        // Mediana
        BigDecimal mediana = calculateMedian(sorted);
        builder.medianaHistorico(mediana);
        
        // Média
        BigDecimal media = historicoPrecos.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(historicoPrecos.size()), 2, RoundingMode.HALF_UP);
        builder.mediaHistorico(media);
        
        // Min/Max
        BigDecimal min = sorted.get(0);
        BigDecimal max = sorted.get(sorted.size() - 1);
        builder.minHistorico(min).maxHistorico(max);
        
        // Desvio padrão
        BigDecimal std = calculateStandardDeviation(historicoPrecos, media);
        builder.stdHistorico(std);
        
        // Volatilidade (coeficiente de variação)
        if (media.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal volatilidade = std.divide(media, 4, RoundingMode.HALF_UP);
            builder.volatilidadeHistorico(volatilidade);
        } else {
            builder.volatilidadeHistorico(BigDecimal.ZERO);
        }
    }
    
    /**
     * Extrai features de liquidez
     */
    private void extractLiquidityFeatures(SkinRaw skinRaw, Features.FeaturesBuilder builder) {
        Integer vendas24h = skinRaw.getVendas24h() != null ? skinRaw.getVendas24h() : 0;
        Integer vendas7d = skinRaw.getVendas7d() != null ? skinRaw.getVendas7d() : 0;
        
        builder.vendas24h(vendas24h)
               .vendas7d(vendas7d);
        
        // Tempo desde última venda
        if (skinRaw.getUltimaVenda() != null) {
            long tempoSec = Duration.between(skinRaw.getUltimaVenda(), LocalDateTime.now()).getSeconds();
            builder.tempoUltimaVendaSec((int) tempoSec);
        } else {
            builder.tempoUltimaVendaSec(Integer.MAX_VALUE);
        }
        
        // Normalização da liquidez (0-1)
        double liquidezNorm = normalizeLiquidity(vendas24h, vendas7d);
        builder.liquidezNorm(BigDecimal.valueOf(liquidezNorm));
    }
    
    /**
     * Extrai features de volatilidade
     */
    private void extractVolatilityFeatures(List<BigDecimal> historicoPrecos, Features.FeaturesBuilder builder) {
        if (historicoPrecos == null || historicoPrecos.size() < 2) {
            builder.volatilidadeNorm(BigDecimal.ZERO);
            return;
        }
        
        // Calcular volatilidade normalizada (0-1)
        double volatilidade = calculateVolatility(historicoPrecos);
        builder.volatilidadeNorm(BigDecimal.valueOf(volatilidade));
    }
    
    /**
     * Extrai features de tempo
     */
    private void extractTimeFeatures(SkinRaw skinRaw, Features.FeaturesBuilder builder) {
        // Z-scores serão calculados posteriormente
        builder.zScorePrecoAtual(BigDecimal.ZERO)
               .zScoreVsConcorrentes(BigDecimal.ZERO)
               .zScoreVsHistorico(BigDecimal.ZERO);
    }
    
    /**
     * Calcula mediana
     */
    private BigDecimal calculateMedian(List<BigDecimal> values) {
        int size = values.size();
        if (size % 2 == 0) {
            BigDecimal mid1 = values.get(size / 2 - 1);
            BigDecimal mid2 = values.get(size / 2);
            return mid1.add(mid2).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        } else {
            return values.get(size / 2);
        }
    }
    
    /**
     * Calcula desvio padrão
     */
    private BigDecimal calculateStandardDeviation(List<BigDecimal> values, BigDecimal mean) {
        if (values.size() < 2) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal variance = values.stream()
                .map(value -> value.subtract(mean).pow(2))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(values.size() - 1), 4, RoundingMode.HALF_UP);
        
        return BigDecimal.valueOf(Math.sqrt(variance.doubleValue()));
    }
    
    /**
     * Normaliza liquidez (0-1)
     */
    private double normalizeLiquidity(int vendas24h, int vendas7d) {
        // Usar percentil 90 como referência
        double max24h = 50.0; // Ajustar conforme necessário
        double max7d = 200.0; // Ajustar conforme necessário
        
        double norm24h = Math.min(vendas24h / max24h, 1.0);
        double norm7d = Math.min(vendas7d / max7d, 1.0);
        
        // Média ponderada (24h tem mais peso)
        return (norm24h * 0.7 + norm7d * 0.3);
    }
    
    /**
     * Calcula volatilidade normalizada
     */
    private double calculateVolatility(List<BigDecimal> prices) {
        if (prices.size() < 2) {
            return 0.0;
        }
        
        // Calcular retornos logarítmicos
        double[] returns = new double[prices.size() - 1];
        for (int i = 1; i < prices.size(); i++) {
            double prev = prices.get(i - 1).doubleValue();
            double curr = prices.get(i).doubleValue();
            if (prev > 0) {
                returns[i - 1] = Math.log(curr / prev);
            }
        }
        
        // Calcular desvio padrão dos retornos
        double mean = java.util.Arrays.stream(returns).average().orElse(0.0);
        double variance = java.util.Arrays.stream(returns)
                .map(r -> Math.pow(r - mean, 2))
                .average()
                .orElse(0.0);
        
        double volatility = Math.sqrt(variance);
        
        // Normalizar para 0-1 (usar percentil 90 como referência)
        double maxVolatility = 0.5; // Ajustar conforme necessário
        return Math.min(volatility / maxVolatility, 1.0);
    }
    
    /**
     * Extrai features de ItemDTO e TradeRecordResponseDTO para o sistema agendado
     */
    public Features extractFeaturesFromItem(ItemDTO item, TradeRecordResponseDTO tradeResponse) {
        Features.FeaturesBuilder builder = Features.builder();
        
        // Dados básicos do item
        builder.skinNameEn(item.getName())
               .precoAtual(item.getPrice() != null ? BigDecimal.valueOf(item.getPrice()) : BigDecimal.ZERO)
               .precoSteam(item.getSteamPrice() != null ? BigDecimal.valueOf(item.getSteamPrice()) : BigDecimal.ZERO)
               .exterior("N/A") // WearDataDTO não tem getWearName()
               .weapon(extractWeaponFromName(item.getName()))
               .rarity(item.getRarity() != null ? item.getRarity() : "N/A")
               .itemType("Skin");
        
        // Extrair preços históricos dos trade records
        List<BigDecimal> historicalPrices = extractHistoricalPrices(tradeResponse);
        extractHistoricalFeatures(historicalPrices, builder);
        
        // Features de liquidez baseadas nos trade records
        extractLiquidityFromTrades(tradeResponse, builder);
        
        // Features de volatilidade
        extractVolatilityFeatures(historicalPrices, builder);
        
        // Features de tempo
        extractTimeFeatures(null, builder);
        
        return builder.build();
    }
    
    /**
     * Extrai preços históricos dos trade records
     */
    private List<BigDecimal> extractHistoricalPrices(TradeRecordResponseDTO tradeResponse) {
        if (tradeResponse == null || !tradeResponse.hasTradeRecords()) {
            return List.of();
        }
        
        return tradeResponse.getTradeRecordList().stream()
            .filter(t -> t.getItem() != null && t.getItem().getPrice() != null)
            .map(t -> BigDecimal.valueOf(t.getItem().getPrice()))
            .collect(Collectors.toList());
    }
    
    /**
     * Extrai features de liquidez dos trade records
     */
    private void extractLiquidityFromTrades(TradeRecordResponseDTO tradeResponse, Features.FeaturesBuilder builder) {
        if (tradeResponse == null || !tradeResponse.hasTradeRecords()) {
            builder.vendas24h(0)
                   .vendas7d(0)
                   .tempoUltimaVendaSec(Integer.MAX_VALUE)
                   .liquidezNorm(BigDecimal.ZERO);
            return;
        }
        
        var trades = tradeResponse.getTradeRecordList();
        int totalTrades = trades.size();
        
        // Simular vendas baseadas no número de trades
        int vendas24h = Math.min(totalTrades / 10, 20); // Estimativa
        int vendas7d = Math.min(totalTrades / 3, 100); // Estimativa
        
        builder.vendas24h(vendas24h)
               .vendas7d(vendas7d)
               .tempoUltimaVendaSec(3600); // 1 hora atrás (estimativa)
        
        // Normalização da liquidez
        double liquidezNorm = normalizeLiquidity(vendas24h, vendas7d);
        builder.liquidezNorm(BigDecimal.valueOf(liquidezNorm));
    }
    
    /**
     * Extrai nome da arma do nome da skin
     */
    private String extractWeaponFromName(String skinName) {
        if (skinName == null) return "Unknown";
        
        // Lista de armas comuns
        String[] weapons = {"AK-47", "M4A4", "M4A1-S", "AWP", "Glock-18", "USP-S", "P250", "Desert Eagle", "Five-SeveN", "Tec-9", "CZ75-Auto", "P2000", "MP9", "MAC-10", "UMP-45", "P90", "PP-Bizon", "MP7", "MP5-SD", "FAMAS", "Galil AR", "M4A1", "AUG", "SG 553", "SCAR-20", "G3SG1", "SSG 08", "AWP", "M249", "Negev", "Nova", "XM1014", "Sawed-Off", "MAG-7", "M249", "Negev"};
        
        for (String weapon : weapons) {
            if (skinName.contains(weapon)) {
                return weapon;
            }
        }
        
        return "Unknown";
    }
}

