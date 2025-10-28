package com.dash.dash_analitics.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuração para a API de itens
 */
@Configuration
public class ApiConfig {
    
    @Value("${dashskins.api.base-url:https://dashskins.com.br}")
    private String baseUrl;
    
    @Value("${dashskins.api.timeout:30000}")
    private int timeout;
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    public int getTimeout() {
        return timeout;
    }
}


