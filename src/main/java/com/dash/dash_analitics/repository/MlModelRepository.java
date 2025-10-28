package com.dash.dash_analitics.repository;

import com.dash.dash_analitics.entity.MlModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositório para modelos de ML
 */
@Repository
public interface MlModelRepository extends JpaRepository<MlModel, Long> {
    
    /**
     * Busca o modelo mais recente por nome
     */
    @Query("SELECT m FROM MlModel m WHERE m.name = :name ORDER BY m.version DESC")
    Optional<MlModel> findLatestByName(@Param("name") String name);
    
    /**
     * Busca todos os modelos por nome ordenados por versão
     */
    @Query("SELECT m FROM MlModel m WHERE m.name = :name ORDER BY m.version DESC")
    java.util.List<MlModel> findByNameOrderByVersionDesc(@Param("name") String name);
    
    /**
     * Conta modelos por nome
     */
    long countByName(String name);
    
    /**
     * Busca a próxima versão para um modelo
     */
    @Query("SELECT COALESCE(MAX(m.version), 0) + 1 FROM MlModel m WHERE m.name = :name")
    Integer findNextVersion(@Param("name") String name);
}


