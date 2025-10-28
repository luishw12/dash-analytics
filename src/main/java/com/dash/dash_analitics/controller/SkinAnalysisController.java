package com.dash.dash_analitics.controller;

import com.dash.dash_analitics.model.AnalysisSummary;
import com.dash.dash_analitics.service.SkinAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/**
 * Controller para análise de skins
 */
@RestController
@RequestMapping("/api/skins/analysis")
@CrossOrigin(origins = "*")
public class SkinAnalysisController {
    
    private final SkinAnalysisService skinAnalysisService;

    public SkinAnalysisController(SkinAnalysisService skinAnalysisService) {
        this.skinAnalysisService = skinAnalysisService;
    }
    
    /**
     * Analisa as skins mais recentes
     * 
     * @param limit Limite de skins para analisar (opcional)
     * @return Resumo da análise em texto
     */
    @PostMapping("/recent")
    public ResponseEntity<String> analyzeRecent(@RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok("Sistema de análise agendada ativo! Verifique os logs para acompanhar as análises automáticas.");
    }
    
    /**
     * Analisa skins com limite específico
     * 
     * @param limit Número de skins para analisar
     * @return Resumo da análise
     */
    @PostMapping("/recent/{limit}")
    public ResponseEntity<String> analyzeRecentWithLimit(@PathVariable Integer limit) {
        return ResponseEntity.ok("Sistema de análise agendada ativo! Verifique os logs para acompanhar as análises automáticas.");
    }
}
