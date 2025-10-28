package com.dash.dash_analitics.service;

import com.dash.dash_analitics.dto.ItemDTO;
import com.dash.dash_analitics.dto.ItemResponseDTO;
import com.dash.dash_analitics.dto.ItemSearchParams;
import com.dash.dash_analitics.dto.TradeRecordResponseDTO;
import com.dash.dash_analitics.model.Features;
import com.dash.dash_analitics.util.AnsiLogger;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Serviço para análise agendada de skins
 */
@Service
public class ScheduledSkinAnalysisService {
    
    
    @Autowired
    private ItemApiService itemApiService;
    
    @Autowired
    private TradeRecordApiService tradeRecordApiService;
    
    @Autowired
    private com.dash.dash_analitics.ml.MlScorer mlScorer;
    
    @Autowired
    private PricingStrategy pricingStrategy;
    
    @Autowired
    private FeatureExtractor featureExtractor;
    
    @Autowired
    private SkinAnalysisService skinAnalysisService;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    
    // Rate limiting: 5 skins por minuto = 12 segundos por skin
    private static final int SKINS_PER_MINUTE = 5;
    private static final long DELAY_BETWEEN_SKINS_MS = 12 * 1000; // 12 segundos
    private static final int MAX_SKINS_PER_CYCLE = 5; // Máximo 5 skins por ciclo de 10 minutos
    
    // Filtro de preço mínimo
    private static final double MIN_PRICE_BRL = 75.0; // Mínimo R$ 75,00
    
    /**
     * Análise agendada que roda a cada 10 minutos
     */
    @Scheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
    public void performScheduledAnalysis() {
        AnsiLogger.logInfo("🚀 Iniciando análise agendada de skins - " + LocalDateTime.now().format(DATE_FORMATTER));
        AnsiLogger.logSeparator("=", 80);
        
        try {
            // Buscar as skins mais relevantes (limitado a 5 por ciclo)
            AnsiLogger.logInfo("🔍 Buscando skins acima de R$ " + MIN_PRICE_BRL + " do site...");
            List<ItemDTO> recentSkins = getRecentSkinsForAnalysis();
            
            if (recentSkins.isEmpty()) {
                AnsiLogger.logWarning("⚠️  Nenhuma skin encontrada para análise");
                return;
            }
            
            // Limitar a 5 skins por ciclo para respeitar rate limiting
            if (recentSkins.size() > MAX_SKINS_PER_CYCLE) {
                recentSkins = recentSkins.subList(0, MAX_SKINS_PER_CYCLE);
            }
            
            AnsiLogger.logSuccess("✅ Encontradas " + recentSkins.size() + " skins para análise");
            AnsiLogger.logInfo("⏱️  Rate limiting: " + SKINS_PER_MINUTE + " skins/minuto (" + (DELAY_BETWEEN_SKINS_MS/1000) + "s entre análises)");
            
            int analyzedCount = 0;
            long startTime = System.currentTimeMillis();
            
            for (int i = 0; i < recentSkins.size(); i++) {
                ItemDTO skin = recentSkins.get(i);
                
                if (skin.getId() != null) {
                    AnsiLogger.logInfo("\n📊 Progresso: " + (i + 1) + "/" + recentSkins.size() + " skins");
                    
                    analyzeSkinById(skin.getId(), skin.getName());
                    analyzedCount++;
                    
                    // Rate limiting: pausa entre análises (exceto na última)
                    if (i < recentSkins.size() - 1) {
                        AnsiLogger.logInfo("⏳ Aguardando " + (DELAY_BETWEEN_SKINS_MS/1000) + " segundos para próxima análise...");
                        try {
                            Thread.sleep(DELAY_BETWEEN_SKINS_MS);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            AnsiLogger.logWarning("⚠️  Thread interrompida durante pausa entre análises");
                            break;
                        }
                    }
                }
            }
            
            long totalTime = System.currentTimeMillis() - startTime;
            long totalTimeSeconds = totalTime / 1000;
            
            AnsiLogger.logSeparator("=", 80);
            AnsiLogger.logSuccess("✅ Análise agendada concluída!");
            AnsiLogger.logInfo("📊 Estatísticas:");
            AnsiLogger.logInfo("   • Skins analisadas: " + analyzedCount + "/" + recentSkins.size());
            AnsiLogger.logInfo("   • Tempo total: " + totalTimeSeconds + " segundos");
            AnsiLogger.logInfo("   • Tempo médio por skin: " + (totalTimeSeconds / Math.max(analyzedCount, 1)) + " segundos");
            AnsiLogger.logInfo("   • Próxima análise em: " + (10 - (totalTimeSeconds / 60)) + " minutos");
            
        } catch (Exception e) {
            AnsiLogger.logError("❌ Erro durante análise agendada: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Analisa uma skin específica por ID com nome (com retry e timeout)
     */
    private void analyzeSkinById(String skinId, String skinName) {
        int maxRetries = 3;
        int retryDelay = 5; // segundos
        
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                analyzeSkinByIdInternal(skinId, skinName);
                return; // Sucesso, sair do loop
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().contains("429")) {
                    // Rate limit exceeded
                    if (attempt < maxRetries) {
                        AnsiLogger.logWarning("⚠️  Rate limit excedido. Tentativa " + attempt + "/" + maxRetries + 
                                            ". Aguardando " + retryDelay + " segundos...");
                        try {
                            Thread.sleep(retryDelay * 1000);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Thread interrompida durante retry", ie);
                        }
                        retryDelay *= 2; // Exponential backoff
                    } else {
                        AnsiLogger.logError("❌ Falha após " + maxRetries + " tentativas: " + e.getMessage());
                    }
                } else {
                    // Outro tipo de erro
                    AnsiLogger.logError("❌ Erro ao analisar skin " + skinId + ": " + e.getMessage());
                    return;
                }
            }
        }
    }
    
    /**
     * Método interno para análise da skin
     */
    private void analyzeSkinByIdInternal(String skinId, String skinName) throws Exception {
        AnsiLogger.logInfo("\n🔍 Analisando Skin: " + skinName + " (ID: " + skinId + ")");
        AnsiLogger.logSeparator("-", 60);
        
        // 1. Buscar dados do item usando a API de deals (que já tem os dados)
        AnsiLogger.logInfo("📡 Buscando dados do item...");
        ItemDTO item = null;
        
        // Primeiro, tentar encontrar o item na lista de deals já carregada
        try {
            ItemResponseDTO dealsResponse = itemApiService.getDeals(50); // Buscar mais deals
            if (dealsResponse != null && dealsResponse.getResults() != null) {
                item = dealsResponse.getResults().stream()
                    .filter(skin -> skinId.equals(skin.getId()))
                    .findFirst()
                    .orElse(null);
            }
        } catch (Exception e) {
            AnsiLogger.logWarning("⚠️  Erro ao buscar deals: " + e.getMessage());
        }
        
        // Se não encontrou nos deals, tentar busca geral
        if (item == null) {
            try {
                ItemResponseDTO itemResponse = itemApiService.searchItemsByTerm(skinId);
                if (itemResponse != null && itemResponse.getResults() != null && !itemResponse.getResults().isEmpty()) {
                    item = itemResponse.getResults().get(0);
                }
            } catch (Exception e) {
                AnsiLogger.logWarning("⚠️  Erro na busca geral: " + e.getMessage());
            }
        }
        
        if (item == null) {
            AnsiLogger.logWarning("⚠️  Nenhum item encontrado para ID: " + skinId);
            return;
        }
        
        // Verificar se o preço está acima do mínimo
        if (item.getPrice() == null || item.getPrice() < MIN_PRICE_BRL) {
            AnsiLogger.logWarning("⚠️  Skin " + item.getName() + " com preço R$ " + 
                (item.getPrice() != null ? String.format("%.2f", item.getPrice()) : "N/A") + 
                " abaixo do mínimo de R$ " + MIN_PRICE_BRL + " - Pulando análise");
            return;
        }
        
        AnsiLogger.logInfo("✅ Item encontrado: " + item.getName() + " - Preço: R$ " + String.format("%.2f", item.getPrice()));
        
        // 2. Buscar trade records
        AnsiLogger.logInfo("📊 Buscando histórico de trades...");
        TradeRecordResponseDTO tradeResponse = tradeRecordApiService.getTradeRecords(skinId);
        
        int tradeCount = 0;
        if (tradeResponse != null && tradeResponse.hasTradeRecords()) {
            tradeCount = tradeResponse.getTradeRecordList().size();
            AnsiLogger.logInfo("✅ " + tradeCount + " trades encontrados");
        } else {
            AnsiLogger.logWarning("⚠️  Nenhum trade record encontrado");
        }
        
        // 3. Extrair features para ML
        AnsiLogger.logInfo("🧠 Extraindo features para análise ML...");
        Features features = featureExtractor.extractFeaturesFromItem(item, tradeResponse);
        
        // 4. Calcular score ML
        AnsiLogger.logInfo("🎯 Calculando score de investimento...");
        double mlScore = 5.0; // Score padrão
        if (mlScorer != null) {
            try {
                mlScore = mlScorer.scoreAdvanced(features);
            } catch (Exception e) {
                AnsiLogger.logWarning("⚠️  Erro ao calcular score ML, usando score padrão: " + e.getMessage());
            }
        } else {
            AnsiLogger.logWarning("⚠️  MlScorer não disponível, usando score padrão");
        }
        
        // 5. Análise de preços
        AnsiLogger.logInfo("💰 Analisando preços e margens...");
        Map<String, Object> priceAnalysis = pricingStrategy.analyzePricing(item, tradeResponse);
        
        // 6. Salvar análise no banco de dados
        saveAnalysisToDatabase(item, tradeResponse, features, mlScore, priceAnalysis);
        
        // 7. Exibir resultados detalhados
        displayDetailedAnalysis(item, tradeResponse, features, mlScore, priceAnalysis);
    }
    
    /**
     * Salva análise no banco de dados para treinamento ML
     */
    private void saveAnalysisToDatabase(ItemDTO item, 
                                      TradeRecordResponseDTO tradeResponse,
                                      Features features, 
                                      double mlScore,
                                      Map<String, Object> priceAnalysis) {
        try {
            AnsiLogger.logInfo("💾 Salvando análise no banco de dados...");
            
            // Criar entidade SkinAnalysis
            com.dash.dash_analitics.entity.SkinAnalysis analysis = new com.dash.dash_analitics.entity.SkinAnalysis();
            
            // Dados básicos
            analysis.setFonte("scheduled_analysis");
            analysis.setSkinNameEn(item.getName());
            analysis.setPrecoAtual(features.getPrecoAtual());
            analysis.setPrecoAnunciar(features.getPrecoAnunciar());
            analysis.setValorLiquido(features.getPrecoAtual().multiply(BigDecimal.valueOf(0.95))); // 5% de taxa
            analysis.setMargem(features.getPrecoAnunciar().subtract(features.getPrecoAtual()));
            analysis.setMargemPct(features.getMargemPct());
            
            // Dados históricos
            analysis.setMedianaConc(BigDecimal.valueOf((Double) priceAnalysis.getOrDefault("medianPrice", 0.0)));
            analysis.setMediaConc(BigDecimal.valueOf((Double) priceAnalysis.getOrDefault("averagePrice", 0.0)));
            analysis.setMinConc(BigDecimal.valueOf((Double) priceAnalysis.getOrDefault("minPrice", 0.0)));
            analysis.setMaxConc(BigDecimal.valueOf((Double) priceAnalysis.getOrDefault("maxPrice", 0.0)));
            analysis.setStdHist(BigDecimal.valueOf((Double) priceAnalysis.getOrDefault("volatility", 0.0)));
            analysis.setVolHist(features.getVolatilidadeHistorico());
            
            // Dados de vendas
            analysis.setVendas24h(features.getVendas24h());
            analysis.setVendas7d(features.getVendas7d());
            analysis.setTempoUltimaVendaSec(features.getTempoUltimaVendaSec());
            
            // Features normalizadas
            analysis.setLiquidezNorm(features.getLiquidezNorm());
            analysis.setVolatilidadeNorm(features.getVolatilidadeNorm());
            
            // Score ML
            analysis.setScore((int) Math.round(mlScore));
            
            // Features JSON
            try {
                ObjectMapper mapper = new ObjectMapper();
                Map<String, Object> featuresMap = new HashMap<>();
                featuresMap.put("precoAtual", features.getPrecoAtual());
                featuresMap.put("margemPct", features.getMargemPct());
                featuresMap.put("liquidezNorm", features.getLiquidezNorm());
                featuresMap.put("volatilidadeNorm", features.getVolatilidadeNorm());
                featuresMap.put("descontoVsMediana", features.getDescontoVsMediana());
                featuresMap.put("rarity", features.getRarity());
                featuresMap.put("exterior", features.getExterior());
                featuresMap.put("weapon", features.getWeapon());
                featuresMap.put("vendas24h", features.getVendas24h());
                featuresMap.put("vendas7d", features.getVendas7d());
                
                analysis.setFeaturesJson(mapper.writeValueAsString(featuresMap));
            } catch (Exception e) {
                AnsiLogger.logWarning("⚠️  Erro ao serializar features: " + e.getMessage());
                analysis.setFeaturesJson("{}");
            }
            
            // Salvar no banco
            skinAnalysisService.saveAnalysis(analysis);
            
            AnsiLogger.logSuccess("✅ Análise salva com sucesso (ID: " + analysis.getId() + ")");
            
        } catch (Exception e) {
            AnsiLogger.logError("❌ Erro ao salvar análise: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Exibe análise detalhada da skin
     */
    private void displayDetailedAnalysis(ItemDTO item, 
                                       TradeRecordResponseDTO tradeResponse,
                                       Features features, 
                                       double mlScore, 
                                       Map<String, Object> priceAnalysis) {
        
        AnsiLogger.logInfo("\n📋 RESULTADO DA ANÁLISE");
        AnsiLogger.logSeparator("=", 50);
        
        // Informações básicas
        AnsiLogger.logInfo("🎮 Nome: " + (item.getName() != null ? item.getName() : "N/A"));
        AnsiLogger.logInfo("🏷️  Market Hash: " + (item.getMarketHashName() != null ? item.getMarketHashName() : "N/A"));
        AnsiLogger.logInfo("🖼️  Ícone: " + (item.getIconUrl() != null ? "Disponível" : "N/A"));
        
        // Preços principais
        AnsiLogger.logSubHeader("💲 ANÁLISE DE PREÇOS");
        double currentPrice = (Double) priceAnalysis.getOrDefault("currentPrice", 0.0);
        double steamPrice = (Double) priceAnalysis.getOrDefault("steamPrice", 0.0);
        double recommendedBuyPrice = (Double) priceAnalysis.getOrDefault("recommendedBuyPrice", currentPrice);
        double recommendedSellPrice = (Double) priceAnalysis.getOrDefault("recommendedSellPrice", currentPrice);
        
        AnsiLogger.logPrice("💰 Preço Atual para COMPRAR: R$ " + String.format("%.2f", currentPrice));
        AnsiLogger.logPrice("💎 Preço Steam: R$ " + String.format("%.2f", steamPrice));
        AnsiLogger.logPrice("🎯 Preço Recomendado Compra: R$ " + String.format("%.2f", recommendedBuyPrice));
        AnsiLogger.logPrice("📈 Preço Recomendado VENDA: R$ " + String.format("%.2f", recommendedSellPrice));
        
        // Cálculo de lucro com taxa de 5%
        double profitBeforeTax = recommendedSellPrice - currentPrice;
        double tax = recommendedSellPrice * 0.05; // 5% de taxa
        double profitAfterTax = profitBeforeTax - tax;
        double profitMargin = currentPrice > 0 ? (profitAfterTax / currentPrice) * 100 : 0;
        
        AnsiLogger.logSubHeader("💵 ANÁLISE DE LUCRO");
        AnsiLogger.logPrice("💸 Taxa de 5%: R$ " + String.format("%.2f", tax));
        AnsiLogger.logPrice("📊 Lucro Bruto: R$ " + String.format("%.2f", profitBeforeTax));
        AnsiLogger.logPrice("💰 Lucro Líquido: R$ " + String.format("%.2f", profitAfterTax));
        AnsiLogger.logPrice("📈 Margem de Lucro: " + String.format("%.2f", profitMargin) + "%");
        
        // Histórico de preços
        AnsiLogger.logSubHeader("📈 HISTÓRICO DE PREÇOS");
        AnsiLogger.logTrade("📊 Média Histórica: R$ " + String.format("%.2f", (Double) priceAnalysis.getOrDefault("averagePrice", 0.0)));
        AnsiLogger.logTrade("📊 Mediana Histórica: R$ " + String.format("%.2f", (Double) priceAnalysis.getOrDefault("medianPrice", 0.0)));
        AnsiLogger.logTrade("📉 Mínimo Histórico: R$ " + String.format("%.2f", (Double) priceAnalysis.getOrDefault("minPrice", 0.0)));
        AnsiLogger.logTrade("📈 Máximo Histórico: R$ " + String.format("%.2f", (Double) priceAnalysis.getOrDefault("maxPrice", 0.0)));
        AnsiLogger.logTrade("📊 Volatilidade: " + String.format("%.2f", (Double) priceAnalysis.getOrDefault("volatility", 0.0)));
        AnsiLogger.logTrade("📈 Tendência: " + priceAnalysis.getOrDefault("trend", "N/A"));
        
        // Features de ML
        AnsiLogger.logSubHeader("🧠 FEATURES DE ML");
        if (features.getRarity() != null) {
            AnsiLogger.logInfo("⭐ Raridade: " + features.getRarity());
        }
        if (features.getExterior() != null) {
            AnsiLogger.logInfo("🎨 Desgaste: " + features.getExterior());
        }
        if (features.getWeapon() != null) {
            AnsiLogger.logInfo("🔫 Arma: " + features.getWeapon());
        }
        if (features.getVolatilidadeHistorico() != null) {
            AnsiLogger.logInfo("📈 Volatilidade Histórica: " + String.format("%.2f", features.getVolatilidadeHistorico()));
        }
        if (features.getLiquidezNorm() != null) {
            AnsiLogger.logInfo("💧 Liquidez Normalizada: " + String.format("%.2f", features.getLiquidezNorm()));
        }
        if (features.getVendas24h() != null) {
            AnsiLogger.logInfo("📊 Vendas 24h: " + features.getVendas24h());
        }
        if (features.getVendas7d() != null) {
            AnsiLogger.logInfo("📊 Vendas 7d: " + features.getVendas7d());
        }
        
        // Estatísticas de trades
        if (tradeResponse != null && tradeResponse.hasTradeRecords()) {
            AnsiLogger.logSubHeader("📊 ESTATÍSTICAS DE TRADES");
            
            var trades = tradeResponse.getTradeRecordList();
            long upgradeCount = trades.stream().filter(t -> Boolean.TRUE.equals(t.getUpgrade())).count();
            long reversableCount = trades.stream().filter(t -> Boolean.TRUE.equals(t.getReversable())).count();
            
            AnsiLogger.logInfo("📈 Total de Trades: " + trades.size());
            AnsiLogger.logInfo("⬆️  Upgrades: " + upgradeCount);
            AnsiLogger.logInfo("🔄 Reversíveis: " + reversableCount);
            
            double minPrice = trades.stream()
                .filter(t -> t.getItem() != null && t.getItem().getPrice() != null)
                .mapToDouble(t -> t.getItem().getPrice())
                .min()
                .orElse(0.0);
            
            double maxPrice = trades.stream()
                .filter(t -> t.getItem() != null && t.getItem().getPrice() != null)
                .mapToDouble(t -> t.getItem().getPrice())
                .max()
                .orElse(0.0);
            
            if (minPrice > 0) {
                AnsiLogger.logInfo("📉 Preço Mínimo Trade: R$ " + String.format("%.2f", minPrice));
            }
            if (maxPrice > 0) {
                AnsiLogger.logInfo("📈 Preço Máximo Trade: R$ " + String.format("%.2f", maxPrice));
            }
        }
        
        // Score de oportunidade (0-100)
        AnsiLogger.logSubHeader("🎯 SCORE DE OPORTUNIDADE");
        double mlScorePercent = (mlScore / 10.0) * 100; // Converter de 0-10 para 0-100
        double priceScore = (Double) priceAnalysis.getOrDefault("opportunityScore", 0.0);
        double finalScore = (mlScorePercent + priceScore) / 2; // Média dos scores
        
        AnsiLogger.logML("🧠 Score ML: " + String.format("%.1f", mlScorePercent) + "/100");
        AnsiLogger.logML("💰 Score de Preço: " + String.format("%.1f", priceScore) + "/100");
        AnsiLogger.logML("🎯 SCORE FINAL: " + String.format("%.1f", finalScore) + "/100");
        
        // Nível de liquidez
        AnsiLogger.logSubHeader("💧 ANÁLISE DE LIQUIDEZ");
        if (features.getLiquidezNorm() != null) {
            double liquidity = features.getLiquidezNorm().doubleValue();
            String liquidityLevel;
            if (liquidity >= 0.8) {
                liquidityLevel = "🟢 ALTA - Fácil de vender";
            } else if (liquidity >= 0.5) {
                liquidityLevel = "🟡 MÉDIA - Venda moderada";
            } else {
                liquidityLevel = "🔴 BAIXA - Difícil de vender";
            }
            AnsiLogger.logInfo("💧 Nível de Liquidez: " + liquidityLevel + " (" + String.format("%.2f", liquidity) + ")");
        }
        
        // Recomendação final
        AnsiLogger.logSubHeader("🎯 RECOMENDAÇÃO FINAL");
        
        if (finalScore >= 80) {
            AnsiLogger.logSuccess("✅ EXCELENTE INVESTIMENTO! Score: " + String.format("%.1f", finalScore) + "/100");
            AnsiLogger.logSuccess("💰 Lucro estimado: R$ " + String.format("%.2f", profitAfterTax) + " (" + String.format("%.1f", profitMargin) + "%)");
        } else if (finalScore >= 60) {
            AnsiLogger.logWarning("⚠️  BOM INVESTIMENTO - Score: " + String.format("%.1f", finalScore) + "/100");
            AnsiLogger.logWarning("💰 Lucro estimado: R$ " + String.format("%.2f", profitAfterTax) + " (" + String.format("%.1f", profitMargin) + "%)");
        } else if (finalScore >= 40) {
            AnsiLogger.logWarning("⚠️  INVESTIMENTO MODERADO - Score: " + String.format("%.1f", finalScore) + "/100");
            AnsiLogger.logWarning("💰 Lucro estimado: R$ " + String.format("%.2f", profitAfterTax) + " (" + String.format("%.1f", profitMargin) + "%)");
        } else {
            AnsiLogger.logError("❌ EVITAR INVESTIMENTO - Score: " + String.format("%.1f", finalScore) + "/100");
            AnsiLogger.logError("💰 Lucro estimado: R$ " + String.format("%.2f", profitAfterTax) + " (" + String.format("%.1f", profitMargin) + "%)");
        }
        
        AnsiLogger.logSeparator("=", 60);
    }
    
    /**
     * Busca as skins mais relevantes usando múltiplas estratégias (otimizado para rate limiting)
     */
    private List<ItemDTO> getRecentSkinsForAnalysis() {
        List<ItemDTO> allSkins = new ArrayList<>();
        
        try {
            // Estratégia 1: Buscar deals/promoções (filtrar por preço)
            AnsiLogger.logInfo("📈 Buscando deals/promoções...");
            ItemResponseDTO dealsResponse = itemApiService.getDeals(10); // Buscar mais para filtrar
            if (dealsResponse != null && dealsResponse.getResults() != null) {
                List<ItemDTO> filteredDeals = dealsResponse.getResults().stream()
                        .filter(skin -> skin.getPrice() != null && skin.getPrice() >= MIN_PRICE_BRL)
                        .limit(2)
                        .collect(Collectors.toList());
                allSkins.addAll(filteredDeals);
                AnsiLogger.logInfo("✅ " + filteredDeals.size() + " deals acima de R$ " + MIN_PRICE_BRL + " encontrados");
            }
        } catch (Exception e) {
            AnsiLogger.logWarning("⚠️  Erro ao buscar deals: " + e.getMessage());
        }
        
        try {
            // Estratégia 2: Buscar skins populares (filtrar por preço)
            AnsiLogger.logInfo("🔥 Buscando skins populares...");
            ItemResponseDTO popularResponse = itemApiService.searchItems(ItemSearchParams.builder()
                    .page(1)
                    .limit(10) // Buscar mais para filtrar
                    .sortBy("popularity")
                    .build());
            if (popularResponse != null && popularResponse.getResults() != null) {
                List<ItemDTO> filteredPopular = popularResponse.getResults().stream()
                        .filter(skin -> skin.getPrice() != null && skin.getPrice() >= MIN_PRICE_BRL)
                        .limit(2)
                        .collect(Collectors.toList());
                allSkins.addAll(filteredPopular);
                AnsiLogger.logInfo("✅ " + filteredPopular.size() + " skins populares acima de R$ " + MIN_PRICE_BRL + " encontradas");
            }
        } catch (Exception e) {
            AnsiLogger.logWarning("⚠️  Erro ao buscar skins populares: " + e.getMessage());
        }
        
        try {
            // Estratégia 3: Buscar skins com desconto (filtrar por preço)
            AnsiLogger.logInfo("💰 Buscando skins com desconto...");
            ItemResponseDTO discountResponse = itemApiService.searchItemsWithDiscount(10);
            if (discountResponse != null && discountResponse.getResults() != null) {
                List<ItemDTO> filteredDiscount = discountResponse.getResults().stream()
                        .filter(skin -> skin.getPrice() != null && skin.getPrice() >= MIN_PRICE_BRL)
                        .limit(1)
                        .collect(Collectors.toList());
                allSkins.addAll(filteredDiscount);
                AnsiLogger.logInfo("✅ " + filteredDiscount.size() + " skins com desconto acima de R$ " + MIN_PRICE_BRL + " encontradas");
            }
        } catch (Exception e) {
            AnsiLogger.logWarning("⚠️  Erro ao buscar skins com desconto: " + e.getMessage());
        }
        
        // Remover duplicatas baseado no ID
        Map<String, ItemDTO> uniqueSkins = allSkins.stream()
                .filter(skin -> skin.getId() != null)
                .collect(Collectors.toMap(
                        ItemDTO::getId,
                        skin -> skin,
                        (existing, replacement) -> existing // Manter o primeiro em caso de duplicata
                ));
        
        List<ItemDTO> finalSkins = new ArrayList<>(uniqueSkins.values());
        
        // Limitar a 5 skins para respeitar rate limiting
        if (finalSkins.size() > MAX_SKINS_PER_CYCLE) {
            finalSkins = finalSkins.subList(0, MAX_SKINS_PER_CYCLE);
        }
        
        AnsiLogger.logSuccess("🎯 Total de skins únicas acima de R$ " + MIN_PRICE_BRL + " selecionadas: " + finalSkins.size());
        return finalSkins;
    }
}

