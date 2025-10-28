package com.dash.dash_analitics;

import com.dash.dash_analitics.dto.TradeRecordResponseDTO;
import com.dash.dash_analitics.service.TradeRecordApiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para o TradeRecordApiService
 */
@SpringBootTest
public class TradeRecordApiServiceTest {
    
    @Autowired
    private TradeRecordApiService tradeRecordApiService;
    
    @Test
    public void testGetTradeRecords() {
        String itemId = "68f5512b90b4cb3fa30d8f83";
        Long timestamp = System.currentTimeMillis();
        
        TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecords(itemId, timestamp);
        
        assertNotNull(response);
        assertTrue(response.hasTradeRecords());
        assertTrue(response.getTradeRecordList().size() > 0);
    }
    
    @Test
    public void testGetTradeRecordsWithoutTimestamp() {
        String itemId = "68f5512b90b4cb3fa30d8f83";
        
        TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecords(itemId);
        
        assertNotNull(response);
        assertNotNull(response.getTradeRecord());
    }
    
    @Test
    public void testGetTradeRecordsWithParams() {
        String itemId = "68f5512b90b4cb3fa30d8f83";
        Long timestamp = System.currentTimeMillis();
        
        TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecordsWithParams(itemId, timestamp);
        
        assertNotNull(response);
        assertNotNull(response.getTradeRecord());
    }
    
    @Test
    public void testGetMultipleTradeRecords() {
        String[] itemIds = {"68f5512b90b4cb3fa30d8f83"};
        Long timestamp = System.currentTimeMillis();
        
        Map<String, TradeRecordResponseDTO> response = 
            tradeRecordApiService.getMultipleTradeRecords(itemIds, timestamp);
        
        assertNotNull(response);
        assertTrue(response.containsKey("68f5512b90b4cb3fa30d8f83"));
        assertNotNull(response.get("68f5512b90b4cb3fa30d8f83"));
    }
    
    @Test
    public void testGetTradeRecordStatistics() {
        String itemId = "68f5512b90b4cb3fa30d8f83";
        Long timestamp = System.currentTimeMillis();
        
        TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecords(itemId, timestamp);
        Map<String, Object> stats = tradeRecordApiService.getTradeRecordStatistics(response);
        
        assertNotNull(stats);
        assertTrue(stats.containsKey("totalRecords"));
        assertTrue(stats.containsKey("averagePrice"));
        assertTrue(stats.containsKey("averageSteamPrice"));
        assertTrue(stats.containsKey("priceRange"));
        assertTrue(stats.containsKey("upgradeCount"));
        assertTrue(stats.containsKey("reversableCount"));
        
        assertTrue((Integer) stats.get("totalRecords") > 0);
    }
    
    @Test
    public void testGetTradeRecordStatisticsWithNullResponse() {
        Map<String, Object> stats = tradeRecordApiService.getTradeRecordStatistics(null);
        
        assertNotNull(stats);
        assertEquals(0, stats.get("totalRecords"));
        assertEquals(0.0, stats.get("averagePrice"));
        assertEquals(0.0, stats.get("averageSteamPrice"));
    }
    
    @Test
    public void testTradeRecordStructure() {
        String itemId = "68f5512b90b4cb3fa30d8f83";
        Long timestamp = System.currentTimeMillis();
        
        TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecords(itemId, timestamp);
        
        assertNotNull(response);
        
        if (response.hasTradeRecords()) {
            var firstRecord = response.getTradeRecordList().get(0);
            
            assertNotNull(firstRecord.getItem());
            assertNotNull(firstRecord.getCreatedAt());
            assertNotNull(firstRecord.getUpdatedAt());
            
            var item = firstRecord.getItem();
            assertNotNull(item.getName());
            assertNotNull(item.getPrice());
            assertNotNull(item.getSteamPrice());
        }
    }
}
