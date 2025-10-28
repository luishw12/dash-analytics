package com.dash.dash_analitics.controller;

import com.dash.dash_analitics.dto.TradeRecordResponseDTO;
import com.dash.dash_analitics.service.TradeRecordApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller para endpoints de trade records
 */
@RestController
@RequestMapping("/api/trade-records")
@CrossOrigin(origins = "*")
public class TradeRecordController {
    
    @Autowired
    private TradeRecordApiService tradeRecordApiService;
    
    /**
     * Busca trade records de um item específico
     * 
     * @param itemId ID do item
     * @param timestamp Timestamp para cache busting (opcional)
     * @return Lista de trade records
     */
    @GetMapping("/item/{itemId}")
    public ResponseEntity<TradeRecordResponseDTO> getTradeRecords(
            @PathVariable String itemId,
            @RequestParam(required = false) Long timestamp) {
        
        TradeRecordResponseDTO response;
        
        if (timestamp != null) {
            response = tradeRecordApiService.getTradeRecords(itemId, timestamp);
        } else {
            response = tradeRecordApiService.getTradeRecords(itemId);
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca trade records de um item com parâmetros customizados
     * 
     * @param itemId ID do item
     * @param timestamp Timestamp para cache busting
     * @return Lista de trade records
     */
    @GetMapping("/item/{itemId}/custom")
    public ResponseEntity<TradeRecordResponseDTO> getTradeRecordsCustom(
            @PathVariable String itemId,
            @RequestParam Long timestamp) {
        
        TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecordsWithParams(itemId, timestamp);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca trade records de múltiplos itens
     * 
     * @param itemIds Array de IDs dos itens (separados por vírgula)
     * @param timestamp Timestamp para cache busting (opcional)
     * @return Map com itemId como chave e lista de trade records como valor
     */
    @GetMapping("/items")
    public ResponseEntity<Map<String, TradeRecordResponseDTO>> getMultipleTradeRecords(
            @RequestParam String[] itemIds,
            @RequestParam(required = false) Long timestamp) {
        
        Map<String, TradeRecordResponseDTO> response;
        
        if (timestamp != null) {
            response = tradeRecordApiService.getMultipleTradeRecords(itemIds, timestamp);
        } else {
            response = tradeRecordApiService.getMultipleTradeRecords(itemIds);
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtém estatísticas dos trade records de um item
     * 
     * @param itemId ID do item
     * @param timestamp Timestamp para cache busting (opcional)
     * @return Estatísticas dos trade records
     */
    @GetMapping("/item/{itemId}/stats")
    public ResponseEntity<Map<String, Object>> getTradeRecordStats(
            @PathVariable String itemId,
            @RequestParam(required = false) Long timestamp) {
        
        TradeRecordResponseDTO response;
        
        if (timestamp != null) {
            response = tradeRecordApiService.getTradeRecords(itemId, timestamp);
        } else {
            response = tradeRecordApiService.getTradeRecords(itemId);
        }
        
        Map<String, Object> stats = tradeRecordApiService.getTradeRecordStatistics(response);
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Busca trade records de um item com filtros específicos
     * 
     * @param itemId ID do item
     * @param timestamp Timestamp para cache busting
     * @param upgrade Filtrar apenas upgrades (opcional)
     * @param reversable Filtrar apenas reversables (opcional)
     * @return Lista de trade records filtrados
     */
    @GetMapping("/item/{itemId}/filtered")
    public ResponseEntity<TradeRecordResponseDTO> getFilteredTradeRecords(
            @PathVariable String itemId,
            @RequestParam Long timestamp,
            @RequestParam(required = false) Boolean upgrade,
            @RequestParam(required = false) Boolean reversable) {
        
        TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecords(itemId, timestamp);
        
        // Aplicar filtros se fornecidos
        if (response != null && response.hasTradeRecords()) {
            var filteredRecords = response.getTradeRecordList().stream()
                    .filter(record -> {
                        if (upgrade != null && !upgrade.equals(record.getUpgrade())) {
                            return false;
                        }
                        if (reversable != null && !reversable.equals(record.getReversable())) {
                            return false;
                        }
                        return true;
                    })
                    .toList();
            
            response.setTradeRecord(filteredRecords);
        }
        
        return ResponseEntity.ok(response);
    }
}
