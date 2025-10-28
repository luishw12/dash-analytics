package com.dash.dash_analitics.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entidade para modelos de ML
 */
@Entity
@Table(name = "ml_model")
@Data
public class MlModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false, length = 64)
    private String name;
    
    @Column(name = "version", nullable = false)
    private Integer version;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Lob
    @Column(name = "model_blob", nullable = false, columnDefinition = "bytea")
    private byte[] modelBlob;
}


