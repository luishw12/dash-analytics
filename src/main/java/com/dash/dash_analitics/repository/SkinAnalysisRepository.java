package com.dash.dash_analitics.repository;

import com.dash.dash_analitics.entity.SkinAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositório para análises de skins
 */
@Repository
public interface SkinAnalysisRepository extends JpaRepository<SkinAnalysis, Long> {
    
    /**
     * Busca análises por nome da skin
     */
    List<SkinAnalysis> findBySkinNameEnOrderByAnalisadoEmDesc(String skinNameEn);
    
    /**
     * Busca análises recentes ordenadas por score
     */
    @Query("SELECT sa FROM SkinAnalysis sa WHERE sa.analisadoEm >= :since ORDER BY sa.score DESC")
    List<SkinAnalysis> findRecentByScore(@Param("since") LocalDateTime since);
    
    /**
     * Busca as últimas N análises para treinamento
     */
    @Query("SELECT sa FROM SkinAnalysis sa ORDER BY sa.analisadoEm DESC")
    List<SkinAnalysis> findLatestForTraining(@Param("limit") int limit);
    
    /**
     * Busca análises por faixa de score
     */
    @Query("SELECT sa FROM SkinAnalysis sa WHERE sa.score BETWEEN :minScore AND :maxScore ORDER BY sa.score DESC")
    List<SkinAnalysis> findByScoreRange(@Param("minScore") int minScore, @Param("maxScore") int maxScore);
    
    /**
     * Conta análises por fonte
     */
    long countByFonte(String fonte);
    
    /**
     * Busca análises de uma fonte específica
     */
    List<SkinAnalysis> findByFonteOrderByAnalisadoEmDesc(String fonte);
}


