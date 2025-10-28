package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para sticker dentro de um trade item
 */
public class TradeStickerDTO {
    
    @JsonProperty("type")
    private String type;
    
    @JsonProperty("value")
    private String value;
    
    // Construtores
    public TradeStickerDTO() {}
    
    public TradeStickerDTO(String type, String value) {
        this.type = type;
        this.value = value;
    }
    
    // Getters e Setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getValue() {
        return value;
    }
    
    public void setValue(String value) {
        this.value = value;
    }
}


