package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para um trade record individual
 */
public class TradeRecordDTO {
    
    @JsonProperty("item")
    private TradeItemDTO item;
    
    @JsonProperty("upgrade")
    private Boolean upgrade;
    
    @JsonProperty("reversable")
    private Boolean reversable;
    
    @JsonProperty("createdAt")
    private String createdAt;
    
    @JsonProperty("updatedAt")
    private String updatedAt;
    
    // Construtores
    public TradeRecordDTO() {}
    
    public TradeRecordDTO(TradeItemDTO item, Boolean upgrade, Boolean reversable, String createdAt, String updatedAt) {
        this.item = item;
        this.upgrade = upgrade;
        this.reversable = reversable;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters e Setters
    public TradeItemDTO getItem() {
        return item;
    }
    
    public void setItem(TradeItemDTO item) {
        this.item = item;
    }
    
    public Boolean getUpgrade() {
        return upgrade;
    }
    
    public void setUpgrade(Boolean upgrade) {
        this.upgrade = upgrade;
    }
    
    public Boolean getReversable() {
        return reversable;
    }
    
    public void setReversable(Boolean reversable) {
        this.reversable = reversable;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
