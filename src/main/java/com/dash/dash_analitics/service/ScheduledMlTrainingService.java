package com.dash.dash_analitics.service;

import com.dash.dash_analitics.ml.MlTrainer;
import com.dash.dash_analitics.util.AnsiLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Service para treinamento agendado de modelos ML
 */
@Service
public class ScheduledMlTrainingService {
    
    @Autowired
    private MlTrainer mlTrainer;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    
    /**
     * Treinamento agendado que roda a cada 2 horas
     */
    @Scheduled(fixedRate = 2 * 60 * 60 * 1000) // 2 horas em millisegundos
    public void performScheduledTraining() {
        AnsiLogger.logInfo("🧠 Iniciando treinamento agendado de ML - " + LocalDateTime.now().format(DATE_FORMATTER));
        AnsiLogger.logSeparator("=", 80);
        
        try {
            // Executar treinamento
            mlTrainer.refitAndPersist();
            
            AnsiLogger.logSuccess("✅ Treinamento ML concluído com sucesso!");
            AnsiLogger.logInfo("🔄 Próximo treinamento em: 2 horas");
            
        } catch (Exception e) {
            AnsiLogger.logError("❌ Erro durante treinamento ML: " + e.getMessage());
            e.printStackTrace();
        }
        
        AnsiLogger.logSeparator("=", 80);
    }
    
    /**
     * Treinamento inicial que roda 5 minutos após a inicialização
     */
    @Scheduled(initialDelay = 5 * 60 * 1000, fixedRate = Long.MAX_VALUE) // 5 minutos de delay, executa apenas uma vez
    public void performInitialTraining() {
        AnsiLogger.logInfo("🚀 Executando treinamento inicial de ML...");
        
        try {
            // Executar treinamento inicial
            mlTrainer.refitAndPersist();
            
            AnsiLogger.logSuccess("✅ Treinamento inicial ML concluído!");
            
        } catch (Exception e) {
            AnsiLogger.logWarning("⚠️  Erro no treinamento inicial ML: " + e.getMessage());
            // Não falha a aplicação se o treinamento inicial falhar
        }
    }
}
