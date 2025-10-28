package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO para wear data dentro de um trade item
 */
public class TradeWearDataDTO {
    
    @JsonProperty("stickers")
    private List<TradeWearStickerDTO> stickers;
    
    @JsonProperty("keychains")
    private List<Integer> keychains;
    
    @JsonProperty("defindex")
    private Integer defindex;
    
    @JsonProperty("floatvalue")
    private Double floatvalue;
    
    @JsonProperty("image")
    private String image;
    
    @JsonProperty("paintindex")
    private Integer paintindex;
    
    @JsonProperty("paintseed")
    private Integer paintseed;
    
    @JsonProperty("quality")
    private Integer quality;
    
    @JsonProperty("rarity")
    private Integer rarity;
    
    // Construtores
    public TradeWearDataDTO() {}
    
    public TradeWearDataDTO(List<TradeWearStickerDTO> stickers, List<Integer> keychains, 
                           Integer defindex, Double floatvalue, String image, 
                           Integer paintindex, Integer paintseed, Integer quality, Integer rarity) {
        this.stickers = stickers;
        this.keychains = keychains;
        this.defindex = defindex;
        this.floatvalue = floatvalue;
        this.image = image;
        this.paintindex = paintindex;
        this.paintseed = paintseed;
        this.quality = quality;
        this.rarity = rarity;
    }
    
    // Getters e Setters
    public List<TradeWearStickerDTO> getStickers() {
        return stickers;
    }
    
    public void setStickers(List<TradeWearStickerDTO> stickers) {
        this.stickers = stickers;
    }
    
    public List<Integer> getKeychains() {
        return keychains;
    }
    
    public void setKeychains(List<Integer> keychains) {
        this.keychains = keychains;
    }
    
    public Integer getDefindex() {
        return defindex;
    }
    
    public void setDefindex(Integer defindex) {
        this.defindex = defindex;
    }
    
    public Double getFloatvalue() {
        return floatvalue;
    }
    
    public void setFloatvalue(Double floatvalue) {
        this.floatvalue = floatvalue;
    }
    
    public String getImage() {
        return image;
    }
    
    public void setImage(String image) {
        this.image = image;
    }
    
    public Integer getPaintindex() {
        return paintindex;
    }
    
    public void setPaintindex(Integer paintindex) {
        this.paintindex = paintindex;
    }
    
    public Integer getPaintseed() {
        return paintseed;
    }
    
    public void setPaintseed(Integer paintseed) {
        this.paintseed = paintseed;
    }
    
    public Integer getQuality() {
        return quality;
    }
    
    public void setQuality(Integer quality) {
        this.quality = quality;
    }
    
    public Integer getRarity() {
        return rarity;
    }
    
    public void setRarity(Integer rarity) {
        this.rarity = rarity;
    }
}


