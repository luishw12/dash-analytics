package com.dash.dash_analitics.model;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Features extraídas para ML
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Features {
    
    // Preços concorrentes
    private BigDecimal medianaConcorrentes;
    private BigDecimal mediaConcorrentes;
    private BigDecimal minConcorrentes;
    private BigDecimal maxConcorrentes;
    private BigDecimal spreadConcorrentes;
    private BigDecimal stdConcorrentes;
    
    // Histórico de preços
    private BigDecimal medianaHistorico;
    private BigDecimal mediaHistorico;
    private BigDecimal minHistorico;
    private BigDecimal maxHistorico;
    private BigDecimal stdHistorico;
    private BigDecimal volatilidadeHistorico;
    
    // Liquidez
    private Integer vendas24h;
    private Integer vendas7d;
    private Integer tempoUltimaVendaSec;
    private BigDecimal liquidezNorm;
    
    // Volatilidade
    private BigDecimal volatilidadeNorm;
    
    // Z-scores
    private BigDecimal zScorePrecoAtual;
    private BigDecimal zScoreVsConcorrentes;
    private BigDecimal zScoreVsHistorico;
    
    // Descontos e margens
    private BigDecimal descontoVsMediana;
    private BigDecimal descontoVsMedia;
    private BigDecimal margemPct;
    private BigDecimal valorLiquido;
    
    // Outros
    private String skinNameEn;
    private BigDecimal precoAtual;
    private BigDecimal precoAnunciar;
    private BigDecimal precoSteam;
    private String exterior;
    private String weapon;
    private String rarity;
    private String itemType;
}
