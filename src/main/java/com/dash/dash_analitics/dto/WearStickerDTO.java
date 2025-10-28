package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para representar adesivos nos dados de desgaste
 */
public class WearStickerDTO {
    
    @JsonProperty("stickerId")
    private Integer stickerId;
    
    @JsonProperty("slot")
    private Integer slot;
    
    @JsonProperty("wear")
    private Double wear;
    
    @JsonProperty("codename")
    private String codename;
    
    @JsonProperty("material")
    private String material;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("scale")
    private Double scale;
    
    @JsonProperty("rotation")
    private Double rotation;
    
    @JsonProperty("offset_x")
    private Double offsetX;
    
    @JsonProperty("offset_y")
    private Double offsetY;
    
    // Construtores
    public WearStickerDTO() {}
    
    public WearStickerDTO(Integer stickerId, Integer slot, Double wear, String codename, 
                         String material, String name) {
        this.stickerId = stickerId;
        this.slot = slot;
        this.wear = wear;
        this.codename = codename;
        this.material = material;
        this.name = name;
    }
    
    // Getters e Setters
    public Integer getStickerId() {
        return stickerId;
    }
    
    public void setStickerId(Integer stickerId) {
        this.stickerId = stickerId;
    }
    
    public Integer getSlot() {
        return slot;
    }
    
    public void setSlot(Integer slot) {
        this.slot = slot;
    }
    
    public Double getWear() {
        return wear;
    }
    
    public void setWear(Double wear) {
        this.wear = wear;
    }
    
    public String getCodename() {
        return codename;
    }
    
    public void setCodename(String codename) {
        this.codename = codename;
    }
    
    public String getMaterial() {
        return material;
    }
    
    public void setMaterial(String material) {
        this.material = material;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Double getScale() {
        return scale;
    }
    
    public void setScale(Double scale) {
        this.scale = scale;
    }
    
    public Double getRotation() {
        return rotation;
    }
    
    public void setRotation(Double rotation) {
        this.rotation = rotation;
    }
    
    public Double getOffsetX() {
        return offsetX;
    }
    
    public void setOffsetX(Double offsetX) {
        this.offsetX = offsetX;
    }
    
    public Double getOffsetY() {
        return offsetY;
    }
    
    public void setOffsetY(Double offsetY) {
        this.offsetY = offsetY;
    }
}


