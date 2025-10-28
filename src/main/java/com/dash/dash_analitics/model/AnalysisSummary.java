package com.dash.dash_analitics.model;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumo da análise de skins
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnalysisSummary {
    
    private int totalAnalisadas;
    private BigDecimal mediaScore;
    private List<TopSkin> top5PorScore;
    private String logResumo;
    
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopSkin {
        private String nome;
        private BigDecimal precoAtual;
        private BigDecimal precoAnunciar;
        private BigDecimal valorLiquido;
        private BigDecimal margemPct;
        private Integer score;
    }
}


