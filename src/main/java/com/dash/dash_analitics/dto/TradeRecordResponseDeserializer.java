package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Deserializador customizado para TradeRecordResponseDTO
 * Lida com a conversão de LinkedHashMap para TradeRecordDTO
 */
public class TradeRecordResponseDeserializer extends JsonDeserializer<TradeRecordResponseDTO> {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public TradeRecordResponseDTO deserialize(JsonParser p, DeserializationContext ctxt) 
            throws IOException, JsonProcessingException {
        
        JsonNode node = p.getCodec().readTree(p);
        TradeRecordResponseDTO response = new TradeRecordResponseDTO();
        
        if (node.has("tradeRecord")) {
            JsonNode tradeRecordNode = node.get("tradeRecord");
            
            if (tradeRecordNode.isArray()) {
                List<TradeRecordDTO> tradeRecords = new ArrayList<>();
                
                for (JsonNode recordNode : tradeRecordNode) {
                    try {
                        TradeRecordDTO tradeRecord = objectMapper.treeToValue(recordNode, TradeRecordDTO.class);
                        tradeRecords.add(tradeRecord);
                    } catch (Exception e) {
                        System.err.println("Erro ao deserializar trade record: " + e.getMessage());
                        // Continua processando outros registros mesmo se um falhar
                    }
                }
                
                response.setTradeRecord(tradeRecords);
            }
        }
        
        return response;
    }
}
