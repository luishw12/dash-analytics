package com.dash.dash_analitics.service;

import com.dash.dash_analitics.config.SkinAnalysisProperties;
import com.dash.dash_analitics.dto.ItemDTO;
import com.dash.dash_analitics.dto.TradeRecordResponseDTO;
import com.dash.dash_analitics.model.Features;
import com.dash.dash_analitics.model.SkinRaw;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Estratégia de preços para skins
 */
@Service
@RequiredArgsConstructor
public class PricingStrategy {
    
    private final SkinAnalysisProperties properties;
    
    /**
     * Sugere preço de venda baseado nos dados da skin
     */
    public BigDecimal suggestPrice(SkinRaw skinRaw, Features features) {
        if (skinRaw.getPrecosConcorrentes() == null || skinRaw.getPrecosConcorrentes().isEmpty()) {
            // Fallback: usar preço atual + 10%
            return skinRaw.getPrecoAtual().multiply(BigDecimal.valueOf(1.10));
        }
        
        // Calcular mediana dos concorrentes
        BigDecimal medianaConcorrentes = calculateMedian(skinRaw.getPrecosConcorrentes());
        
        // Ajustar por liquidez
        BigDecimal precoAjustado = adjustByLiquidity(medianaConcorrentes, features);
        
        // Aplicar margem de segurança mínima
        BigDecimal precoMinimo = skinRaw.getPrecoAtual().multiply(BigDecimal.valueOf(1.05));
        
        return precoAjustado.max(precoMinimo);
    }
    
    /**
     * Calcula valor líquido aplicando taxa de venda
     */
    public BigDecimal calculateLiquidValue(BigDecimal precoVenda) {
        BigDecimal taxa = BigDecimal.valueOf(properties.getTaxaVenda());
        return precoVenda.multiply(BigDecimal.ONE.subtract(taxa));
    }
    
    /**
     * Calcula margem absoluta
     */
    public BigDecimal calculateMargin(BigDecimal precoAtual, BigDecimal valorLiquido) {
        return valorLiquido.subtract(precoAtual);
    }
    
    /**
     * Calcula margem percentual
     */
    public BigDecimal calculateMarginPercentage(BigDecimal precoAtual, BigDecimal valorLiquido) {
        if (precoAtual.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return valorLiquido.subtract(precoAtual)
                .divide(precoAtual, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
    
    /**
     * Calcula mediana de uma lista de preços
     */
    private BigDecimal calculateMedian(List<BigDecimal> precos) {
        if (precos == null || precos.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        List<BigDecimal> sorted = precos.stream()
                .sorted()
                .toList();
        
        int size = sorted.size();
        if (size % 2 == 0) {
            BigDecimal mid1 = sorted.get(size / 2 - 1);
            BigDecimal mid2 = sorted.get(size / 2);
            return mid1.add(mid2).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        } else {
            return sorted.get(size / 2);
        }
    }
    
    /**
     * Ajusta preço baseado na liquidez
     */
    private BigDecimal adjustByLiquidity(BigDecimal precoBase, Features features) {
        if (features.getLiquidezNorm() == null) {
            return precoBase;
        }
        
        double liquidez = features.getLiquidezNorm().doubleValue();
        
        if (liquidez < 0.3) {
            // Liquidez baixa: reduzir preço
            return precoBase.multiply(BigDecimal.ONE.subtract(BigDecimal.valueOf(properties.getReducaoLiquidezBaixa())));
        } else if (liquidez > 0.7) {
            // Liquidez alta: aumentar preço
            return precoBase.multiply(BigDecimal.ONE.add(BigDecimal.valueOf(properties.getAumentoLiquidezAlta())));
        }
        
        return precoBase;
    }
    
    /**
     * Calcula desconto vs mediana
     */
    public BigDecimal calculateDiscountVsMedian(BigDecimal precoAtual, BigDecimal medianaConcorrentes) {
        if (medianaConcorrentes == null || medianaConcorrentes.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        return medianaConcorrentes.subtract(precoAtual)
                .divide(medianaConcorrentes, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
    
    /**
     * Análise completa de preços para o sistema agendado
     */
    public Map<String, Object> analyzePricing(ItemDTO item, TradeRecordResponseDTO tradeResponse) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Preço atual
        Double currentPrice = item.getPrice();
        Double steamPrice = item.getSteamPrice();
        
        analysis.put("currentPrice", currentPrice);
        analysis.put("steamPrice", steamPrice);
        
        if (tradeResponse != null && tradeResponse.hasTradeRecords()) {
            var trades = tradeResponse.getTradeRecordList();
            
            // Preços históricos
            List<Double> historicalPrices = trades.stream()
                .filter(t -> t.getItem() != null && t.getItem().getPrice() != null)
                .map(t -> t.getItem().getPrice())
                .collect(Collectors.toList());
            
            if (!historicalPrices.isEmpty()) {
                // Estatísticas básicas
                double averagePrice = historicalPrices.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                double minPrice = historicalPrices.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
                double maxPrice = historicalPrices.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
                double medianPrice = calculateMedian(historicalPrices.stream()
                    .map(BigDecimal::valueOf)
                    .collect(Collectors.toList())).doubleValue();
                
                analysis.put("averagePrice", averagePrice);
                analysis.put("minPrice", minPrice);
                analysis.put("maxPrice", maxPrice);
                analysis.put("medianPrice", medianPrice);
                
                // Volatilidade
                double variance = historicalPrices.stream()
                    .mapToDouble(price -> Math.pow(price - averagePrice, 2))
                    .average().orElse(0.0);
                double volatility = Math.sqrt(variance);
                analysis.put("volatility", volatility);
                
                // Preços recomendados
                double recommendedBuyPrice = calculateRecommendedBuyPrice(currentPrice, averagePrice, medianPrice);
                double recommendedSellPrice = calculateRecommendedSellPrice(currentPrice, averagePrice, medianPrice, volatility);
                
                analysis.put("recommendedBuyPrice", recommendedBuyPrice);
                analysis.put("recommendedSellPrice", recommendedSellPrice);
                
                // Margem de lucro
                if (currentPrice != null && currentPrice > 0) {
                    double profitMargin = ((recommendedSellPrice - currentPrice) / currentPrice) * 100;
                    analysis.put("profitMargin", profitMargin);
                }
                
                // Análise de tendência
                String trend = analyzeTrend(historicalPrices);
                analysis.put("trend", trend);
                
                // Score de oportunidade
                double opportunityScore = calculateOpportunityScore(currentPrice, averagePrice, medianPrice, volatility);
                analysis.put("opportunityScore", opportunityScore);
            }
        }
        
        return analysis;
    }
    
    /**
     * Calcula preço recomendado para compra
     */
    private double calculateRecommendedBuyPrice(Double currentPrice, double averagePrice, double medianPrice) {
        if (currentPrice == null) return 0.0;
        
        // Usar o menor entre preço atual, média e mediana
        double basePrice = Math.min(Math.min(currentPrice, averagePrice), medianPrice);
        
        // Aplicar desconto de 5% para margem de segurança
        return basePrice * 0.95;
    }
    
    /**
     * Calcula preço recomendado para venda
     */
    private double calculateRecommendedSellPrice(Double currentPrice, double averagePrice, double medianPrice, double volatility) {
        if (currentPrice == null) return 0.0;
        
        // Usar a média entre preço atual, média e mediana
        double basePrice = (currentPrice + averagePrice + medianPrice) / 3.0;
        
        // Ajustar pela volatilidade (mais volatilidade = preço mais alto)
        double volatilityAdjustment = 1.0 + (volatility * 0.1);
        
        return basePrice * volatilityAdjustment;
    }
    
    /**
     * Analisa tendência dos preços
     */
    private String analyzeTrend(List<Double> prices) {
        if (prices.size() < 2) return "INSUFICIENTE";
        
        // Pegar os últimos 30% dos preços para análise de tendência
        int startIndex = Math.max(0, (int) (prices.size() * 0.7));
        List<Double> recentPrices = prices.subList(startIndex, prices.size());
        
        if (recentPrices.size() < 2) return "INSUFICIENTE";
        
        double firstPrice = recentPrices.get(0);
        double lastPrice = recentPrices.get(recentPrices.size() - 1);
        double change = ((lastPrice - firstPrice) / firstPrice) * 100;
        
        if (change > 5) return "ALTA";
        if (change < -5) return "BAIXA";
        return "ESTÁVEL";
    }
    
    /**
     * Calcula score de oportunidade (0-100)
     */
    private double calculateOpportunityScore(Double currentPrice, double averagePrice, double medianPrice, double volatility) {
        if (currentPrice == null) return 0.0;
        
        double score = 50.0; // Base score
        
        // Desconto vs média
        double discountVsAverage = ((averagePrice - currentPrice) / averagePrice) * 100;
        score += Math.min(discountVsAverage * 2, 20); // Máximo +20 pontos
        
        // Desconto vs mediana
        double discountVsMedian = ((medianPrice - currentPrice) / medianPrice) * 100;
        score += Math.min(discountVsMedian * 2, 20); // Máximo +20 pontos
        
        // Penalizar alta volatilidade
        if (volatility > averagePrice * 0.2) {
            score -= 15;
        }
        
        // Bonus para preços baixos vs histórico
        if (currentPrice < averagePrice * 0.9) {
            score += 10;
        }
        
        return Math.max(0, Math.min(100, score));
    }
    
}

