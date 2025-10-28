package com.dash.dash_analitics.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Métricas de treinamento/validação de ML
 */
@Entity
@Table(name = "ml_training_metrics")
@Data
public class MlTrainingMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "model_name", nullable = false, length = 64)
    private String modelName;

    @Column(name = "version", nullable = false)
    private Integer version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "examples")
    private Integer examples;

    @Column(name = "features")
    private Integer features;

    @Column(name = "cv_folds")
    private Integer cvFolds;

    @Column(name = "rmse")
    private Double rmse;

    @Column(name = "mae")
    private Double mae;

    @Column(name = "r2")
    private Double r2;

    @Column(name = "trainer_info", length = 512)
    private String trainerInfo;
}

