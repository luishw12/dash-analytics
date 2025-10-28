package com.dash.dash_analitics.example;

import com.dash.dash_analitics.dto.TradeRecordResponseDTO;
import com.dash.dash_analitics.service.TradeRecordApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Exemplo de uso do TradeRecordApiService
 */
@Component
public class TradeRecordServiceExample implements CommandLineRunner {
    
    @Autowired
    private TradeRecordApiService tradeRecordApiService;
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("Running TradeRecordServiceExample...");
        
        // Exemplo 1: Buscar trade records de um item específico
        String itemId = "68f5512b90b4cb3fa30d8f83";
        Long timestamp = System.currentTimeMillis();
        
        try {
            TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecords(itemId, timestamp);
            
            if (response != null && response.hasTradeRecords()) {
                System.out.println("Total de trade records encontrados: " + response.getTradeRecordList().size());
                
                // Mostrar alguns exemplos
                response.getTradeRecordList().stream()
                        .limit(3)
                        .forEach(record -> {
                            if (record.getItem() != null) {
                                System.out.println("Item: " + record.getItem().getName() + 
                                                 " - Preço: $" + record.getItem().getPrice() + 
                                                 " - Steam: $" + record.getItem().getSteamPrice() +
                                                 " - Upgrade: " + record.getUpgrade() +
                                                 " - Reversable: " + record.getReversable());
                            }
                        });
                
                // Obter estatísticas
                Map<String, Object> stats = tradeRecordApiService.getTradeRecordStatistics(response);
                System.out.println("\nEstatísticas:");
                System.out.println("Total de records: " + stats.get("totalRecords"));
                System.out.println("Preço médio: $" + stats.get("averagePrice"));
                System.out.println("Preço médio Steam: $" + stats.get("averageSteamPrice"));
                System.out.println("Upgrades: " + stats.get("upgradeCount"));
                System.out.println("Reversables: " + stats.get("reversableCount"));
            }
            
        } catch (Exception e) {
            System.err.println("Erro ao buscar trade records: " + e.getMessage());
        }
        
        // Exemplo 2: Buscar trade records de múltiplos itens
        try {
            String[] itemIds = {"68f5512b90b4cb3fa30d8f83", "68f5512b90b4cb3fa30d8f84"};
            Map<String, TradeRecordResponseDTO> multipleResponse = 
                tradeRecordApiService.getMultipleTradeRecords(itemIds, timestamp);
            
            System.out.println("\nMúltiplos itens:");
            multipleResponse.forEach((id, resp) -> {
                if (resp != null && resp.hasTradeRecords()) {
                    System.out.println("Item " + id + ": " + resp.getTradeRecordList().size() + " records");
                }
            });
            
        } catch (Exception e) {
            System.err.println("Erro ao buscar múltiplos trade records: " + e.getMessage());
        }
    }
}
