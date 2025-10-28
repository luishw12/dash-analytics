package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO para item dentro de um trade record
 */
public class TradeItemDTO {
    
    @JsonProperty("appID")
    private Integer appID;
    
    @JsonProperty("contextID")
    private Integer contextID;
    
    @JsonProperty("assetid")
    private String assetid;
    
    @JsonProperty("classid")
    private String classid;
    
    @JsonProperty("instanceid")
    private String instanceid;
    
    @JsonProperty("icon_url")
    private String iconUrl;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("market_hash_name")
    private String marketHashName;
    
    @JsonProperty("price")
    private Double price;
    
    @JsonProperty("steamPrice")
    private Double steamPrice;
    
    @JsonProperty("wear_data")
    private TradeWearDataDTO wearData;
    
    @JsonProperty("stickers")
    private List<TradeStickerDTO> stickers;
    
    // Construtores
    public TradeItemDTO() {}
    
    public TradeItemDTO(Integer appID, Integer contextID, String assetid, String classid, 
                       String instanceid, String iconUrl, String name, String marketHashName, 
                       Double price, Double steamPrice, TradeWearDataDTO wearData, 
                       List<TradeStickerDTO> stickers) {
        this.appID = appID;
        this.contextID = contextID;
        this.assetid = assetid;
        this.classid = classid;
        this.instanceid = instanceid;
        this.iconUrl = iconUrl;
        this.name = name;
        this.marketHashName = marketHashName;
        this.price = price;
        this.steamPrice = steamPrice;
        this.wearData = wearData;
        this.stickers = stickers;
    }
    
    // Getters e Setters
    public Integer getAppID() {
        return appID;
    }
    
    public void setAppID(Integer appID) {
        this.appID = appID;
    }
    
    public Integer getContextID() {
        return contextID;
    }
    
    public void setContextID(Integer contextID) {
        this.contextID = contextID;
    }
    
    public String getAssetid() {
        return assetid;
    }
    
    public void setAssetid(String assetid) {
        this.assetid = assetid;
    }
    
    public String getClassid() {
        return classid;
    }
    
    public void setClassid(String classid) {
        this.classid = classid;
    }
    
    public String getInstanceid() {
        return instanceid;
    }
    
    public void setInstanceid(String instanceid) {
        this.instanceid = instanceid;
    }
    
    public String getIconUrl() {
        return iconUrl;
    }
    
    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getMarketHashName() {
        return marketHashName;
    }
    
    public void setMarketHashName(String marketHashName) {
        this.marketHashName = marketHashName;
    }
    
    public Double getPrice() {
        return price;
    }
    
    public void setPrice(Double price) {
        this.price = price;
    }
    
    public Double getSteamPrice() {
        return steamPrice;
    }
    
    public void setSteamPrice(Double steamPrice) {
        this.steamPrice = steamPrice;
    }
    
    public TradeWearDataDTO getWearData() {
        return wearData;
    }
    
    public void setWearData(TradeWearDataDTO wearData) {
        this.wearData = wearData;
    }
    
    public List<TradeStickerDTO> getStickers() {
        return stickers;
    }
    
    public void setStickers(List<TradeStickerDTO> stickers) {
        this.stickers = stickers;
    }
}


