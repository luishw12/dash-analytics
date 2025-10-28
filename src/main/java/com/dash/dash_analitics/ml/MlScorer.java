package com.dash.dash_analitics.ml;

import com.dash.dash_analitics.config.SkinAnalysisProperties;
import com.dash.dash_analitics.entity.MlModel;
import com.dash.dash_analitics.model.Features;
import com.dash.dash_analitics.repository.MlModelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
// Imports do Tribuo removidos para simplificar

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Scorer de ML usando Tribuo
 */
@Component
@Slf4j
public class MlScorer {
    
    private final MlModelRepository mlModelRepository;
    private final SkinAnalysisProperties properties;
    
    public MlScorer(MlModelRepository mlModelRepository, SkinAnalysisProperties properties) {
        this.mlModelRepository = mlModelRepository;
        this.properties = properties;
    }
    
    private Object currentModel;
    private boolean modelLoaded = false;
    
    /**
     * Carrega o modelo mais recente
     */
    public void loadLatestModel() {
        try {
            Optional<MlModel> modelOpt = mlModelRepository.findLatestByName(properties.getModelName());
            if (modelOpt.isPresent()) {
                MlModel model = modelOpt.get();
                currentModel = deserializeModelAdvanced(model.getModelBlob());
                modelLoaded = true;
                log.info("Modelo ML carregado: {} v{}", model.getName(), model.getVersion());
            } else {
                log.info("Nenhum modelo ML encontrado, usando fallback");
                modelLoaded = false;
            }
        } catch (Exception e) {
            log.error("Erro ao carregar modelo ML", e);
            modelLoaded = false;
        }
    }


    // Método removido - usando apenas modelo simplificado

    private double getRarityScore(String rarity) {
        if (rarity == null) return 0.0;
        switch (rarity.toLowerCase()) {
            case "consumer": return 1.0;
            case "industrial": return 2.0;
            case "milspec": return 3.0;
            case "restricted": return 4.0;
            case "classified": return 5.0;
            case "covert": return 6.0;
            case "secreto": return 7.0;
            default: return 0.0;
        }
    }

    private double getExteriorScore(String exterior) {
        if (exterior == null) return 0.0;
        switch (exterior.toLowerCase()) {
            case "factory new": return 1.0;
            case "minimal wear": return 2.0;
            case "field-tested": return 3.0;
            case "well-worn": return 4.0;
            case "battle-scarred": return 5.0;
            default: return 0.0;
        }
    }

    // Método removido - usando apenas modelo simplificado

    private Object deserializeModelAdvanced(byte[] modelBlob) throws IOException {
        // Implementação simplificada - usar apenas o modelo simplificado
        // Em produção, implementar deserialização real do modelo
        return null;
    }
    
    /**
     * Calcula score usando ML ou fallback
     */
    public int score(Features features) {
        if (!modelLoaded || currentModel == null) {
            log.debug("Modelo ML não carregado, usando fallback");
            return calculateFallbackScore(features);
        }
        
        try {
            // Usar modelo simplificado
            @SuppressWarnings("unchecked")
            com.dash.dash_analitics.ml.MlTrainer.SimpleRegressionModel model = 
                (com.dash.dash_analitics.ml.MlTrainer.SimpleRegressionModel) currentModel;
            
            // Fazer predição
            double rawScore = model.predict(features);
            
            // Normalizar para 0-100
            int score = (int) Math.max(0, Math.min(100, rawScore));
            
            log.debug("Score ML calculado: {} (raw: {})", score, rawScore);
            return score;
            
        } catch (Exception e) {
            log.error("Erro ao calcular score com ML, usando fallback", e);
            return calculateFallbackScore(features);
        }
    }
    
    /**
     * Calcula score avançado usando ML ou fallback
     */
    public double scoreAdvanced(Features features) {
        if (!modelLoaded || currentModel == null) {
            log.debug("Modelo ML não carregado, usando fallback avançado");
            return calculateAdvancedFallbackScore(features);
        }
        
        try {
            // Usar modelo simplificado
            @SuppressWarnings("unchecked")
            com.dash.dash_analitics.ml.MlTrainer.SimpleRegressionModel model = 
                (com.dash.dash_analitics.ml.MlTrainer.SimpleRegressionModel) currentModel;
            
            // Fazer predição
            double rawScore = model.predict(features);
            
            // Normalizar para 0-100
            double score = Math.max(0, Math.min(100, rawScore));
            
            log.debug("Score ML avançado calculado: {} (raw: {})", score, rawScore);
            return score;
            
        } catch (Exception e) {
            log.error("Erro ao calcular score avançado com ML, usando fallback", e);
            return calculateAdvancedFallbackScore(features);
        }
    }
    
    /**
     * Calcula score usando fórmula determinística (fallback)
     */
    private int calculateFallbackScore(Features features) {
        if (features.getMargemPct() == null || features.getLiquidezNorm() == null || 
            features.getVolatilidadeNorm() == null || features.getDescontoVsMediana() == null) {
            return 50; // Score neutro se dados insuficientes
        }
        
        double margemPct = features.getMargemPct().doubleValue();
        double liquidezNorm = features.getLiquidezNorm().doubleValue();
        double volatilidadeNorm = features.getVolatilidadeNorm().doubleValue();
        double descontoVsMediana = features.getDescontoVsMediana().doubleValue();
        
        // Fórmula: 0.5*margem + 0.3*liquidez + 0.3*desconto - 0.2*volatilidade
        double score = properties.getPesoMargem() * margemPct +
                      properties.getPesoLiquidez() * liquidezNorm * 100 +
                      properties.getPesoDesconto() * descontoVsMediana -
                      properties.getPesoVolatilidade() * volatilidadeNorm * 100;
        
        return (int) Math.max(0, Math.min(100, score));
    }
    
    /**
     * Calcula score avançado usando fórmula determinística (fallback)
     */
    private double calculateAdvancedFallbackScore(Features features) {
        if (features.getMargemPct() == null || features.getLiquidezNorm() == null || 
            features.getVolatilidadeNorm() == null || features.getDescontoVsMediana() == null) {
            return 50.0; // Score neutro se dados insuficientes
        }
        
        double margemPct = features.getMargemPct().doubleValue();
        double liquidezNorm = features.getLiquidezNorm().doubleValue();
        double volatilidadeNorm = features.getVolatilidadeNorm().doubleValue();
        double descontoVsMediana = features.getDescontoVsMediana().doubleValue();
        
        // Fórmula mais sofisticada para score avançado
        double score = properties.getPesoMargem() * margemPct +
                      properties.getPesoLiquidez() * liquidezNorm * 100 +
                      properties.getPesoDesconto() * descontoVsMediana -
                      properties.getPesoVolatilidade() * volatilidadeNorm * 100;
        
        // Ajustes adicionais baseados em outras features
        if (features.getVendas24h() != null && features.getVendas24h() > 0) {
            score += Math.min(10, features.getVendas24h() * 0.5); // Bonus por vendas recentes
        }
        
        if (features.getVendas7d() != null && features.getVendas7d() > 0) {
            score += Math.min(5, features.getVendas7d() * 0.1); // Bonus por vendas semanais
        }
        
        // Penalty por alta volatilidade
        if (volatilidadeNorm > 0.8) {
            score -= 15; // Penalty significativo
        } else if (volatilidadeNorm > 0.6) {
            score -= 8; // Penalty moderado
        }
        
        // Bonus por liquidez alta
        if (liquidezNorm > 0.8) {
            score += 10; // Bonus significativo
        } else if (liquidezNorm > 0.6) {
            score += 5; // Bonus moderado
        }
        
        return Math.max(0, Math.min(100, score));
    }
    
    
    /**
     * Deserializa modelo do banco
     */
    private Object deserializeModel(byte[] modelBlob) throws IOException {
        // Implementação simplificada - em produção, usar deserialização real do Tribuo
        return null;
    }
    
    /**
     * Serializa modelo para o banco
     */
    public byte[] serializeModel(Object model) throws IOException {
        // Implementação simplificada - em produção, usar serialização real do Tribuo
        return new byte[0];
    }
    
    /**
     * Verifica se modelo está carregado
     */
    public boolean isModelLoaded() {
        return modelLoaded;
    }
    
    /**
     * Define modelo atual
     */
    public void setModel(Object model) {
        this.currentModel = model;
        this.modelLoaded = true;
    }
}
