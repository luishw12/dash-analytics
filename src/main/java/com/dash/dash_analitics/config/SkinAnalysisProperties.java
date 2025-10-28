package com.dash.dash_analitics.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propriedades de configuração para análise de skins
 */
@Component
@ConfigurationProperties(prefix = "skins.analysis")
@Data
public class SkinAnalysisProperties {
    
    /**
     * Taxa de venda padrão (5%)
     */
    private double taxaVenda = 0.05;
    
    /**
     * Timeout da API em milissegundos (5 segundos)
     */
    private int apiTimeoutMs = 5000;
    
    /**
     * TTL do cache em segundos (90 segundos)
     */
    private int cacheTtlSeconds = 90;
    
    /**
     * Limite padrão de skins para análise (30)
     */
    private int limit = 30;
    
    /**
     * Nome do modelo ML
     */
    private String modelName = "skin_analysis_model";
    
    /**
     * Número de exemplos para treinamento
     */
    private int trainingExamples = 100;
    
    /**
     * Peso da margem no score (0.5)
     */
    private double pesoMargem = 0.5;
    
    /**
     * Peso da liquidez no score (0.3)
     */
    private double pesoLiquidez = 0.3;
    
    /**
     * Peso do desconto vs mediana no score (0.3)
     */
    private double pesoDesconto = 0.3;
    
    /**
     * Peso da volatilidade no score (0.2)
     */
    private double pesoVolatilidade = 0.2;
    
    /**
     * Percentual de redução de preço para liquidez baixa (1-3%)
     */
    private double reducaoLiquidezBaixa = 0.02;
    
    /**
     * Percentual de aumento de preço para liquidez alta (0.5-1%)
     */
    private double aumentoLiquidezAlta = 0.0075;
}


