package com.dash.dash_analitics.repository;

import com.dash.dash_analitics.entity.MlTrainingMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MlTrainingMetricsRepository extends JpaRepository<MlTrainingMetrics, Long> {

    @Query("SELECT m FROM MlTrainingMetrics m WHERE m.modelName = :name ORDER BY m.version DESC, m.createdAt DESC")
    List<MlTrainingMetrics> findByModelNameOrderByVersionDesc(@Param("name") String name);
}

