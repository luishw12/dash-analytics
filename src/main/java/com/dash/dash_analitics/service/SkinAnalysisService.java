package com.dash.dash_analitics.service;

import com.dash.dash_analitics.config.SkinAnalysisProperties;
import com.dash.dash_analitics.entity.SkinAnalysis;
import com.dash.dash_analitics.ml.MlScorer;
import com.dash.dash_analitics.ml.MlTrainer;
import com.dash.dash_analitics.model.AnalysisSummary;
import com.dash.dash_analitics.model.Features;
import com.dash.dash_analitics.model.SkinRaw;
import com.dash.dash_analitics.repository.SkinAnalysisRepository;
import com.dash.dash_analitics.util.AnsiLogger;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service principal para análise de skins
 */
@Service
@Slf4j
public class SkinAnalysisService {
    
    private final SkinAnalysisRepository skinAnalysisRepository;
    private final ItemApiService itemApiService;
    private final PricingStrategy pricingStrategy;
    private final FeatureExtractor featureExtractor;
    private final MlScorer mlScorer;
    private final MlTrainer mlTrainer;
    private final AnsiLogger ansiLogger;
    private final SkinAnalysisProperties properties;
    private final ObjectMapper objectMapper;
    
    public SkinAnalysisService(SkinAnalysisRepository skinAnalysisRepository,
                              ItemApiService itemApiService,
                              PricingStrategy pricingStrategy,
                              FeatureExtractor featureExtractor,
                              MlScorer mlScorer,
                              MlTrainer mlTrainer,
                              AnsiLogger ansiLogger,
                              SkinAnalysisProperties properties,
                              ObjectMapper objectMapper) {
        this.skinAnalysisRepository = skinAnalysisRepository;
        this.itemApiService = itemApiService;
        this.pricingStrategy = pricingStrategy;
        this.featureExtractor = featureExtractor;
        this.mlScorer = mlScorer;
        this.mlTrainer = mlTrainer;
        this.ansiLogger = ansiLogger;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Analisa as skins mais recentes
     */
    public AnalysisSummary analyzeRecent(int limit) {
        log.info("Iniciando análise de {} skins mais recentes", limit);
        
        // Carregar modelo ML
        mlScorer.loadLatestModel();
        
        // Buscar skins recentes
        List<SkinRaw> recentSkins = fetchRecentSkins(limit);
        
        List<AnalysisSummary.TopSkin> topSkins = new ArrayList<>();
        int totalAnalisadas = 0;
        BigDecimal totalScore = BigDecimal.ZERO;
        int boasOportunidades = 0;
        
        for (SkinRaw skin : recentSkins) {
            try {
                // Analisar skin
                SkinAnalysis analysis = analyzeSkin(skin);
                
                // Salvar análise
                skinAnalysisRepository.save(analysis);
                
                // Log colorido
                logSkinAnalysis(skin, analysis);
                
                // Coletar dados para resumo
                totalAnalisadas++;
                totalScore = totalScore.add(BigDecimal.valueOf(analysis.getScore()));
                
                if (analysis.getScore() > 80) {
                    boasOportunidades++;
                }
                
                // Adicionar aos top 5 se for bom
                if (topSkins.size() < 5 || analysis.getScore() > topSkins.get(topSkins.size() - 1).getScore()) {
                    AnalysisSummary.TopSkin topSkin = AnalysisSummary.TopSkin.builder()
                            .nome(skin.getSkinNameEn())
                            .precoAtual(skin.getPrecoAtual())
                            .precoAnunciar(analysis.getPrecoAnunciar())
                            .valorLiquido(analysis.getValorLiquido())
                            .margemPct(analysis.getMargemPct())
                            .score(analysis.getScore())
                            .build();
                    
                    topSkins.add(topSkin);
                    topSkins.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
                    if (topSkins.size() > 5) {
                        topSkins.remove(topSkins.size() - 1);
                    }
                }
                
            } catch (Exception e) {
                log.error("Erro ao analisar skin {}: {}", skin.getSkinNameEn(), e.getMessage());
                ansiLogger.logErro("Erro ao analisar " + skin.getSkinNameEn() + ": " + e.getMessage());
            }
        }
        
        // Re-treinar modelo
        try {
            mlTrainer.refitAndPersist();
        } catch (Exception e) {
            log.error("Erro ao re-treinar modelo", e);
        }
        
        // Calcular média
        BigDecimal mediaScore = totalAnalisadas > 0 ? 
                totalScore.divide(BigDecimal.valueOf(totalAnalisadas), 1, RoundingMode.HALF_UP) : 
                BigDecimal.ZERO;
        
        // Log resumo
        ansiLogger.logResumoGeral(totalAnalisadas, mediaScore, boasOportunidades);
        
        // Montar resumo
        String logResumo = buildLogResumo(totalAnalisadas, mediaScore, boasOportunidades, topSkins);
        
        return AnalysisSummary.builder()
                .totalAnalisadas(totalAnalisadas)
                .mediaScore(mediaScore)
                .top5PorScore(topSkins)
                .logResumo(logResumo)
                .build();
    }
    
    /**
     * Busca skins recentes da API
     */
    @Cacheable(value = "recentSkins", key = "#limit")
    private List<SkinRaw> fetchRecentSkins(int limit) {
        try {
            // Buscar itens recentes
            var response = itemApiService.getAllItems();
            
            if (response == null || response.getResults() == null) {
                return new ArrayList<>();
            }
            
            // Filtrar apenas luvas, skins e armas, depois converter para SkinRaw
            return response.getResults().stream()
                    .filter(this::isValidSkinType)
                    .limit(limit)
                    .map(this::convertToSkinRaw)
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            log.error("Erro ao buscar skins recentes", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Verifica se o item é um tipo válido (luva, skin ou arma)
     */
    private boolean isValidSkinType(com.dash.dash_analitics.dto.ItemDTO item) {
        if (item == null || item.getName() == null) {
            return false;
        }
        
        String name = item.getName().toLowerCase();
        
        // Excluir tipos não desejados
        if (name.contains("music kit") || 
            name.contains("music") ||
            name.contains("case") || 
            name.contains("key") ||
            name.contains("sticker") ||
            name.contains("graffiti") ||
            name.contains("patch") ||
            name.contains("pin") ||
            name.contains("agent") ||
            name.contains("operation") ||
            name.contains("pass") ||
            name.contains("coin") ||
            name.contains("medal") ||
            name.contains("souvenir") ||
            name.contains("★") && !name.contains("knife") && !name.contains("gloves")) {
            return false;
        }
        
        // Incluir apenas luvas, skins de armas e facas
        return name.contains("ak-47") ||
               name.contains("m4a4") ||
               name.contains("m4a1") ||
               name.contains("awp") ||
               name.contains("glock") ||
               name.contains("usp") ||
               name.contains("p250") ||
               name.contains("tec-9") ||
               name.contains("five-seven") ||
               name.contains("cz75") ||
               name.contains("deagle") ||
               name.contains("r8") ||
               name.contains("nova") ||
               name.contains("xm1014") ||
               name.contains("mag-7") ||
               name.contains("sawed-off") ||
               name.contains("m249") ||
               name.contains("negev") ||
               name.contains("mac-10") ||
               name.contains("mp9") ||
               name.contains("mp7") ||
               name.contains("ump-45") ||
               name.contains("p90") ||
               name.contains("pp-bizon") ||
               name.contains("mp5") ||
               name.contains("famas") ||
               name.contains("galil") ||
               name.contains("ak-47") ||
               name.contains("m4a4") ||
               name.contains("m4a1") ||
               name.contains("aug") ||
               name.contains("sg 553") ||
               name.contains("awp") ||
               name.contains("ssg 08") ||
               name.contains("scar-20") ||
               name.contains("g3sg1") ||
               name.contains("knife") ||
               name.contains("gloves") ||
               name.contains("★");
    }
    
    /**
     * Converte ItemDTO para SkinRaw
     */
    private SkinRaw convertToSkinRaw(com.dash.dash_analitics.dto.ItemDTO item) {
        return SkinRaw.builder()
                .skinNameEn(item.getName())
                .precoAtual(BigDecimal.valueOf(item.getPrice()))
                .precoSteam(BigDecimal.valueOf(item.getSteamPrice()))
                .exterior(item.getExterior())
                .weapon(item.getWeapon())
                .rarity(item.getRarity())
                .itemType(item.getItemType())
                .fonte("dashskins_api")
                .assetId(item.getAssetid())
                .build();
    }
    
    /**
     * Analisa uma skin individual
     */
    private SkinAnalysis analyzeSkin(SkinRaw skin) throws Exception {
        // Extrair features
        Features features = featureExtractor.extract(skin);
        
        // Sugerir preço
        BigDecimal precoAnunciar = pricingStrategy.suggestPrice(skin, features);
        
        // Calcular valor líquido
        BigDecimal valorLiquido = pricingStrategy.calculateLiquidValue(precoAnunciar);
        
        // Calcular margens
        BigDecimal margem = pricingStrategy.calculateMargin(skin.getPrecoAtual(), valorLiquido);
        BigDecimal margemPct = pricingStrategy.calculateMarginPercentage(skin.getPrecoAtual(), valorLiquido);
        
        // Calcular desconto vs mediana
        BigDecimal descontoVsMediana = pricingStrategy.calculateDiscountVsMedian(
                skin.getPrecoAtual(), features.getMedianaConcorrentes());
        
        // Atualizar features com dados calculados
        features.setPrecoAnunciar(precoAnunciar);
        features.setValorLiquido(valorLiquido);
        features.setMargemPct(margemPct);
        features.setDescontoVsMediana(descontoVsMediana);
        
        // Calcular score
        int score = (int) Math.round(mlScorer.scoreAdvanced(features));
        
        // Criar análise
        SkinAnalysis analysis = new SkinAnalysis();
        analysis.setFonte(skin.getFonte());
        analysis.setSkinNameEn(skin.getSkinNameEn());
        analysis.setPrecoAtual(skin.getPrecoAtual());
        analysis.setPrecoAnunciar(precoAnunciar);
        analysis.setValorLiquido(valorLiquido);
        analysis.setMargem(margem);
        analysis.setMargemPct(margemPct);
        analysis.setMedianaConc(features.getMedianaConcorrentes());
        analysis.setMediaConc(features.getMediaConcorrentes());
        analysis.setMinConc(features.getMinConcorrentes());
        analysis.setMaxConc(features.getMaxConcorrentes());
        analysis.setStdHist(features.getStdHistorico());
        analysis.setVolHist(features.getVolatilidadeHistorico());
        analysis.setVendas24h(features.getVendas24h());
        analysis.setVendas7d(features.getVendas7d());
        analysis.setTempoUltimaVendaSec(features.getTempoUltimaVendaSec());
        analysis.setLiquidezNorm(features.getLiquidezNorm());
        analysis.setVolatilidadeNorm(features.getVolatilidadeNorm());
        analysis.setScore(score);
        analysis.setFeaturesJson(objectMapper.writeValueAsString(features));
        analysis.setAnalisadoEm(LocalDateTime.now());
        
        return analysis;
    }
    
    
    /**
     * Log da análise de uma skin
     */
    private void logSkinAnalysis(SkinRaw skin, SkinAnalysis analysis) {
        ansiLogger.logSkinHeader(skin.getSkinNameEn(), skin.getExterior());
        ansiLogger.logPrecoAtual(skin.getPrecoAtual());
        ansiLogger.logPrecoSugerido(analysis.getPrecoAnunciar());
        ansiLogger.logValorLiquido(analysis.getValorLiquido(), properties.getTaxaVenda());
        ansiLogger.logMargem(analysis.getMargem(), analysis.getMargemPct());
        
        if (analysis.getMedianaConc() != null) {
            ansiLogger.logConcorrentes(
                    analysis.getMedianaConc(),
                    analysis.getMediaConc(),
                    analysis.getMinConc(),
                    analysis.getMaxConc()
            );
        }
        
        ansiLogger.logLiquidez(
                analysis.getVendas24h(),
                analysis.getVendas7d(),
                formatTempoUltimaVenda(analysis.getTempoUltimaVendaSec())
        );
        
        if (analysis.getVolHist() != null) {
            ansiLogger.logVolatilidade(analysis.getVolHist());
        }
        
        ansiLogger.logScore(analysis.getScore());
        ansiLogger.logFooter();
    }
    
    /**
     * Formata tempo da última venda
     */
    private String formatTempoUltimaVenda(Integer segundos) {
        if (segundos == null || segundos == Integer.MAX_VALUE) {
            return "N/A";
        }
        
        if (segundos < 3600) {
            return (segundos / 60) + "m";
        } else if (segundos < 86400) {
            return (segundos / 3600) + "h";
        } else {
            return (segundos / 86400) + "d";
        }
    }
    
    /**
     * Constrói resumo em texto
     */
    private String buildLogResumo(int total, BigDecimal media, int boas, List<AnalysisSummary.TopSkin> top5) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RESUMO DA ANÁLISE ===\n");
        sb.append("Total analisadas: ").append(total).append("\n");
        sb.append("Média de score: ").append(media).append("\n");
        sb.append("Boas oportunidades (score > 80): ").append(boas).append("\n\n");
        
        sb.append("TOP 5 POR SCORE:\n");
        for (int i = 0; i < top5.size(); i++) {
            AnalysisSummary.TopSkin skin = top5.get(i);
            sb.append(String.format("%d. %s - Score: %d - Preço: R$ %.2f - Margem: %.2f%%\n",
                    i + 1, skin.getNome(), skin.getScore(), skin.getPrecoAtual(), skin.getMargemPct()));
        }
        
        return sb.toString();
    }
    
    /**
     * Salva uma análise no banco de dados
     */
    public SkinAnalysis saveAnalysis(SkinAnalysis analysis) {
        return skinAnalysisRepository.save(analysis);
    }
    
    /**
     * Dados de mercado (simplificado)
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    private static class MarketData {
        private List<BigDecimal> precosConcorrentes;
        private List<BigDecimal> historicoPrecos;
        private Integer vendas24h;
        private Integer vendas7d;
        private LocalDateTime ultimaVenda;
    }
}
