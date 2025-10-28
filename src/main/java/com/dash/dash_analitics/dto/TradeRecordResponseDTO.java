package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.util.List;
import java.util.ArrayList;

/**
 * DTO para resposta da API de trade records
 */
@JsonDeserialize(using = TradeRecordResponseDeserializer.class)
public class TradeRecordResponseDTO {
    
    @JsonProperty("tradeRecord")
    private List<TradeRecordDTO> tradeRecord;
    
    
    // Construtores
    public TradeRecordResponseDTO() {
        this.tradeRecord = new ArrayList<>();
    }
    
    public TradeRecordResponseDTO(List<TradeRecordDTO> tradeRecord) {
        this.tradeRecord = tradeRecord != null ? tradeRecord : new ArrayList<>();
    }
    
    // Getters e Setters
    public List<TradeRecordDTO> getTradeRecord() {
        return tradeRecord;
    }
    
    public void setTradeRecord(List<TradeRecordDTO> tradeRecord) {
        this.tradeRecord = tradeRecord != null ? tradeRecord : new ArrayList<>();
    }
    
    // Método auxiliar para verificar se há dados
    public boolean hasTradeRecords() {
        return tradeRecord != null && !tradeRecord.isEmpty();
    }
    
    // Método auxiliar para obter a lista de trade records
    public List<TradeRecordDTO> getTradeRecordList() {
        return tradeRecord != null ? tradeRecord : new ArrayList<>();
    }
    
}
