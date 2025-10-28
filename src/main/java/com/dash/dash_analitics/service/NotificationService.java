package com.dash.dash_analitics.service;

import com.dash.dash_analitics.entity.MlTrainingMetrics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${notifications.email.to:}")
    private String emailTo;

    public void notifyTrainingResult(MlTrainingMetrics metrics) {
        // If email not configured or mailSender not available, log and return
        if (mailSender == null || emailTo == null || emailTo.isBlank()) {
            log.info("Notificação de treinamento: {} v{} | RMSE={} MAE={} R2={} (email desabilitado)",
                    metrics.getModelName(), metrics.getVersion(), metrics.getRmse(), metrics.getMae(), metrics.getR2());
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(emailTo);
            msg.setSubject("Treinamento ML concluído: " + metrics.getModelName() + " v" + metrics.getVersion());
            msg.setText("Resumo do treinamento:\n" +
                    "Modelo: " + metrics.getModelName() + "\n" +
                    "Versão: " + metrics.getVersion() + "\n" +
                    "Exemplos: " + metrics.getExamples() + " | Features: " + metrics.getFeatures() + "\n" +
                    "Folds: " + metrics.getCvFolds() + "\n" +
                    "RMSE: " + metrics.getRmse() + "\n" +
                    "MAE: " + metrics.getMae() + "\n" +
                    "R2: " + metrics.getR2() + "\n" +
                    "Treinadores: " + metrics.getTrainerInfo());
            mailSender.send(msg);
            log.info("Notificação de treinamento enviada para {}", emailTo);
        } catch (MailException ex) {
            log.warn("Falha ao enviar notificação por email: {}", ex.getMessage());
        }
    }
}

