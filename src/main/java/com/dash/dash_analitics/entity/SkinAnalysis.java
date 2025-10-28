package com.dash.dash_analitics.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade para análise de skins
 */
@Entity
@Table(name = "skin_analysis", indexes = {
    @Index(name = "idx_skin_name_en", columnList = "skin_name_en"),
    @Index(name = "idx_score_desc", columnList = "score DESC"),
    @Index(name = "idx_analisado_em", columnList = "analisado_em")
})
@Data
public class SkinAnalysis {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "fonte", nullable = false, length = 64)
    private String fonte;
    
    @Column(name = "skin_name_en", nullable = false, length = 255)
    private String skinNameEn;
    
    @Column(name = "preco_atual", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoAtual;
    
    @Column(name = "preco_anunciar", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoAnunciar;
    
    @Column(name = "valor_liquido", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorLiquido;
    
    @Column(name = "margem", nullable = false, precision = 12, scale = 2)
    private BigDecimal margem;
    
    @Column(name = "margem_pct", nullable = false, precision = 7, scale = 3)
    private BigDecimal margemPct;
    
    @Column(name = "mediana_conc", precision = 12, scale = 2)
    private BigDecimal medianaConc;
    
    @Column(name = "media_conc", precision = 12, scale = 2)
    private BigDecimal mediaConc;
    
    @Column(name = "min_conc", precision = 12, scale = 2)
    private BigDecimal minConc;
    
    @Column(name = "max_conc", precision = 12, scale = 2)
    private BigDecimal maxConc;
    
    @Column(name = "std_hist", precision = 12, scale = 4)
    private BigDecimal stdHist;
    
    @Column(name = "vol_hist", precision = 12, scale = 4)
    private BigDecimal volHist;
    
    @Column(name = "vendas_24h")
    private Integer vendas24h;
    
    @Column(name = "vendas_7d")
    private Integer vendas7d;
    
    @Column(name = "tempo_ultima_venda_sec")
    private Integer tempoUltimaVendaSec;
    
    @Column(name = "liquidez_norm", precision = 7, scale = 4)
    private BigDecimal liquidezNorm;
    
    @Column(name = "volatilidade_norm", precision = 7, scale = 4)
    private BigDecimal volatilidadeNorm;
    
    @Column(name = "score", nullable = false)
    private Integer score;
    
    @Column(name = "features_json", columnDefinition = "VARCHAR(4000)", nullable = false)
    private String featuresJson;
    
    @CreationTimestamp
    @Column(name = "analisado_em", nullable = false)
    private LocalDateTime analisadoEm;
}
