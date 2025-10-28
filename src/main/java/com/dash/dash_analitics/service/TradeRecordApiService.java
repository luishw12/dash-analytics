package com.dash.dash_analitics.service;

import com.dash.dash_analitics.config.ApiConfig;
import com.dash.dash_analitics.dto.TradeRecordResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * Service para consumir a API de trade records do DashSkins
 */
@Service
public class TradeRecordApiService {
    
    private final RestTemplate restTemplate;
    private final ApiConfig apiConfig;
    
    @Autowired
    public TradeRecordApiService(RestTemplate restTemplate, ApiConfig apiConfig) {
        this.restTemplate = restTemplate;
        this.apiConfig = apiConfig;
    }
    
    /**
     * Busca trade records de um item específico
     * 
     * @param itemId ID do item
     * @param timestamp Timestamp para cache busting
     * @return Lista de trade records
     */
    public TradeRecordResponseDTO getTradeRecords(String itemId, Long timestamp) {
        String baseUrl = apiConfig.getBaseUrl();
        String url = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/api/item/{itemId}/trade-record")
                .queryParam("t", timestamp)
                .buildAndExpand(itemId)
                .toUriString();
        
        return restTemplate.getForObject(url, TradeRecordResponseDTO.class);
    }
    
    /**
     * Busca trade records de um item específico com timestamp atual
     * 
     * @param itemId ID do item
     * @return Lista de trade records
     */
    public TradeRecordResponseDTO getTradeRecords(String itemId) {
        return getTradeRecords(itemId, System.currentTimeMillis());
    }
    
    /**
     * Busca trade records de um item com parâmetros customizados
     * 
     * @param itemId ID do item
     * @param timestamp Timestamp para cache busting
     * @return Lista de trade records
     */
    public TradeRecordResponseDTO getTradeRecordsWithParams(String itemId, Long timestamp) {
        String baseUrl = apiConfig.getBaseUrl();
        
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("t", timestamp);
        
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/api/item/{itemId}/trade-record");
        
        queryParams.forEach(builder::queryParam);
        
        URI uri = builder.buildAndExpand(itemId).toUri();
        
        return restTemplate.getForObject(uri, TradeRecordResponseDTO.class);
    }
    
    /**
     * Busca trade records de múltiplos itens
     * 
     * @param itemIds Array de IDs dos itens
     * @param timestamp Timestamp para cache busting
     * @return Map com itemId como chave e lista de trade records como valor
     */
    public Map<String, TradeRecordResponseDTO> getMultipleTradeRecords(String[] itemIds, Long timestamp) {
        Map<String, TradeRecordResponseDTO> results = new HashMap<>();
        
        for (String itemId : itemIds) {
            try {
                TradeRecordResponseDTO response = getTradeRecords(itemId, timestamp);
                results.put(itemId, response);
            } catch (Exception e) {
                // Log error but continue with other items
                System.err.println("Erro ao buscar trade records para item " + itemId + ": " + e.getMessage());
            }
        }
        
        return results;
    }
    
    /**
     * Busca trade records de múltiplos itens com timestamp atual
     * 
     * @param itemIds Array de IDs dos itens
     * @return Map com itemId como chave e lista de trade records como valor
     */
    public Map<String, TradeRecordResponseDTO> getMultipleTradeRecords(String[] itemIds) {
        return getMultipleTradeRecords(itemIds, System.currentTimeMillis());
    }
    
    /**
     * Obtém estatísticas dos trade records
     * 
     * @param response Response com trade records
     * @return Map com estatísticas
     */
    public Map<String, Object> getTradeRecordStatistics(TradeRecordResponseDTO response) {
        Map<String, Object> stats = new HashMap<>();
        
        if (response == null || !response.hasTradeRecords()) {
            stats.put("totalRecords", 0);
            stats.put("averagePrice", 0.0);
            stats.put("averageSteamPrice", 0.0);
            stats.put("priceRange", Map.of("min", 0.0, "max", 0.0));
            stats.put("upgradeCount", 0);
            stats.put("reversableCount", 0);
            return stats;
        }
        
        var records = response.getTradeRecordList();
        int totalRecords = records.size();
        
        // Calcular preços
        double totalPrice = records.stream()
                .filter(record -> record.getItem() != null && record.getItem().getPrice() != null)
                .mapToDouble(record -> record.getItem().getPrice())
                .sum();
        
        double totalSteamPrice = records.stream()
                .filter(record -> record.getItem() != null && record.getItem().getSteamPrice() != null)
                .mapToDouble(record -> record.getItem().getSteamPrice())
                .sum();
        
        double averagePrice = totalRecords > 0 ? totalPrice / totalRecords : 0.0;
        double averageSteamPrice = totalRecords > 0 ? totalSteamPrice / totalRecords : 0.0;
        
        // Calcular range de preços
        double minPrice = records.stream()
                .filter(record -> record.getItem() != null && record.getItem().getPrice() != null)
                .mapToDouble(record -> record.getItem().getPrice())
                .min()
                .orElse(0.0);
        
        double maxPrice = records.stream()
                .filter(record -> record.getItem() != null && record.getItem().getPrice() != null)
                .mapToDouble(record -> record.getItem().getPrice())
                .max()
                .orElse(0.0);
        
        // Contar upgrades e reversables
        long upgradeCount = records.stream()
                .filter(record -> Boolean.TRUE.equals(record.getUpgrade()))
                .count();
        
        long reversableCount = records.stream()
                .filter(record -> Boolean.TRUE.equals(record.getReversable()))
                .count();
        
        stats.put("totalRecords", totalRecords);
        stats.put("averagePrice", averagePrice);
        stats.put("averageSteamPrice", averageSteamPrice);
        stats.put("priceRange", Map.of("min", minPrice, "max", maxPrice));
        stats.put("upgradeCount", upgradeCount);
        stats.put("reversableCount", reversableCount);
        
        return stats;
    }
}
