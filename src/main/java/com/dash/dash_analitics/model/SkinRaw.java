package com.dash.dash_analitics.model;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Dados brutos de uma skin
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkinRaw {
    
    private String skinNameEn;
    private BigDecimal precoAtual;
    private BigDecimal precoSteam;
    private String exterior;
    private String weapon;
    private String rarity;
    private String itemType;
    private List<BigDecimal> precosConcorrentes;
    private List<BigDecimal> historicoPrecos;
    private List<LocalDateTime> historicoTimestamps;
    private Integer vendas24h;
    private Integer vendas7d;
    private LocalDateTime ultimaVenda;
    private String fonte;
    private String assetId;
    private String classId;
    private String instanceId;
}


