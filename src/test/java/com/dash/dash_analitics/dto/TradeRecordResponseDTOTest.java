package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste para verificar se o deserializador customizado funciona corretamente
 */
public class TradeRecordResponseDTOTest {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Test
    public void testDeserializationWithLinkedHashMap() throws Exception {
        // Simula a resposta da API com LinkedHashMap
        String jsonResponse = """
        {
            "tradeRecord": [
                {
                    "item": {
                        "appID": 730,
                        "contextID": 2,
                        "assetid": "1234567890",
                        "classid": "1234567890",
                        "instanceid": "1234567890",
                        "icon_url": "https://example.com/icon.png",
                        "name": "AK-47 | Redline",
                        "market_hash_name": "AK-47 | Redline (Field-Tested)",
                        "price": 15.50,
                        "steamPrice": 20.00,
                        "wear_data": {
                            "floatvalue": 0.15,
                            "defindex": 1,
                            "paintindex": 1,
                            "paintseed": 1,
                            "quality": 1,
                            "rarity": 1,
                            "image": "https://example.com/image.png",
                            "stickers": [],
                            "keychains": []
                        },
                        "stickers": []
                    },
                    "upgrade": false,
                    "reversable": true,
                    "createdAt": "2025-10-27T19:00:00Z",
                    "updatedAt": "2025-10-27T19:00:00Z"
                }
            ]
        }
        """;
        
        // Deserializa usando o deserializador customizado
        TradeRecordResponseDTO response = objectMapper.readValue(jsonResponse, TradeRecordResponseDTO.class);
        
        // Verifica se a deserialização foi bem-sucedida
        assertNotNull(response);
        assertTrue(response.hasTradeRecords());
        assertEquals(1, response.getTradeRecordList().size());
        
        TradeRecordDTO firstRecord = response.getTradeRecordList().get(0);
        assertNotNull(firstRecord.getItem());
        assertEquals("AK-47 | Redline", firstRecord.getItem().getName());
        assertEquals(15.50, firstRecord.getItem().getPrice());
        assertEquals(20.00, firstRecord.getItem().getSteamPrice());
        assertEquals(false, firstRecord.getUpgrade());
        assertEquals(true, firstRecord.getReversable());
    }
    
    @Test
    public void testDeserializationWithEmptyList() throws Exception {
        String jsonResponse = """
        {
            "tradeRecord": []
        }
        """;
        
        TradeRecordResponseDTO response = objectMapper.readValue(jsonResponse, TradeRecordResponseDTO.class);
        
        assertNotNull(response);
        assertFalse(response.hasTradeRecords());
        assertTrue(response.getTradeRecordList().isEmpty());
    }
    
    @Test
    public void testDeserializationWithNullTradeRecord() throws Exception {
        String jsonResponse = """
        {
            "tradeRecord": null
        }
        """;
        
        TradeRecordResponseDTO response = objectMapper.readValue(jsonResponse, TradeRecordResponseDTO.class);
        
        assertNotNull(response);
        assertFalse(response.hasTradeRecords());
        assertTrue(response.getTradeRecordList().isEmpty());
    }
    
    @Test
    public void testDeserializationWithMultipleRecords() throws Exception {
        String jsonResponse = """
        {
            "tradeRecord": [
                {
                    "item": {
                        "appID": 730,
                        "contextID": 2,
                        "assetid": "1234567890",
                        "classid": "1234567890",
                        "instanceid": "1234567890",
                        "icon_url": "https://example.com/icon1.png",
                        "name": "AK-47 | Redline",
                        "market_hash_name": "AK-47 | Redline (Field-Tested)",
                        "price": 15.50,
                        "steamPrice": 20.00,
                        "wear_data": null,
                        "stickers": []
                    },
                    "upgrade": false,
                    "reversable": true,
                    "createdAt": "2025-10-27T19:00:00Z",
                    "updatedAt": "2025-10-27T19:00:00Z"
                },
                {
                    "item": {
                        "appID": 730,
                        "contextID": 2,
                        "assetid": "1234567891",
                        "classid": "1234567891",
                        "instanceid": "1234567891",
                        "icon_url": "https://example.com/icon2.png",
                        "name": "AWP | Dragon Lore",
                        "market_hash_name": "AWP | Dragon Lore (Factory New)",
                        "price": 2500.00,
                        "steamPrice": 3000.00,
                        "wear_data": null,
                        "stickers": []
                    },
                    "upgrade": true,
                    "reversable": false,
                    "createdAt": "2025-10-27T20:00:00Z",
                    "updatedAt": "2025-10-27T20:00:00Z"
                }
            ]
        }
        """;
        
        TradeRecordResponseDTO response = objectMapper.readValue(jsonResponse, TradeRecordResponseDTO.class);
        
        assertNotNull(response);
        assertTrue(response.hasTradeRecords());
        assertEquals(2, response.getTradeRecordList().size());
        
        // Verifica o primeiro registro
        TradeRecordDTO firstRecord = response.getTradeRecordList().get(0);
        assertEquals("AK-47 | Redline", firstRecord.getItem().getName());
        assertEquals(15.50, firstRecord.getItem().getPrice());
        assertEquals(false, firstRecord.getUpgrade());
        assertEquals(true, firstRecord.getReversable());
        
        // Verifica o segundo registro
        TradeRecordDTO secondRecord = response.getTradeRecordList().get(1);
        assertEquals("AWP | Dragon Lore", secondRecord.getItem().getName());
        assertEquals(2500.00, secondRecord.getItem().getPrice());
        assertEquals(true, secondRecord.getUpgrade());
        assertEquals(false, secondRecord.getReversable());
    }
}
