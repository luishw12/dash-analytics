package com.dash.dash_analitics.controller;

import com.dash.dash_analitics.entity.MlTrainingMetrics;
import com.dash.dash_analitics.repository.MlTrainingMetricsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// @RestController
@RequestMapping("/api/ml")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class MlDashboardController {

    private final MlTrainingMetricsRepository metricsRepository;

    @GetMapping("/metrics/{modelName}")
    public ResponseEntity<List<MlTrainingMetrics>> getMetrics(@PathVariable String modelName) {
        return ResponseEntity.ok(metricsRepository.findByModelNameOrderByVersionDesc(modelName));
    }
}

