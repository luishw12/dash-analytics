package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para representar os parâmetros de query da API
 */
public class QueryDTO {
    
    @JsonProperty("search")
    private String search;
    
    @JsonProperty("item_type")
    private String itemType;
    
    @JsonProperty("rarity")
    private String rarity;
    
    @JsonProperty("itemset")
    private String itemset;
    
    @JsonProperty("exterior")
    private String exterior;
    
    @JsonProperty("weapon")
    private String weapon;
    
    @JsonProperty("has_sticker")
    private String hasSticker;
    
    @JsonProperty("has_charm")
    private String hasCharm;
    
    @JsonProperty("has_stattrak")
    private String hasStatTrak;
    
    @JsonProperty("is_souvenir")
    private String isSouvenir;
    
    @JsonProperty("is_instant")
    private String isInstant;
    
    @JsonProperty("price_min")
    private String priceMin;
    
    @JsonProperty("price_max")
    private String priceMax;
    
    @JsonProperty("page")
    private String page;
    
    @JsonProperty("limit")
    private String limit;
    
    @JsonProperty("t")
    private String timestamp;
    
    // Construtores
    public QueryDTO() {}
    
    public QueryDTO(String search, String itemType, String rarity, String itemset, 
                   String exterior, String weapon, String hasSticker, String hasCharm, 
                   String hasStatTrak, String isSouvenir, String isInstant, 
                   String priceMin, String priceMax, String page, String limit, String timestamp) {
        this.search = search;
        this.itemType = itemType;
        this.rarity = rarity;
        this.itemset = itemset;
        this.exterior = exterior;
        this.weapon = weapon;
        this.hasSticker = hasSticker;
        this.hasCharm = hasCharm;
        this.hasStatTrak = hasStatTrak;
        this.isSouvenir = isSouvenir;
        this.isInstant = isInstant;
        this.priceMin = priceMin;
        this.priceMax = priceMax;
        this.page = page;
        this.limit = limit;
        this.timestamp = timestamp;
    }
    
    // Getters e Setters
    public String getSearch() {
        return search;
    }
    
    public void setSearch(String search) {
        this.search = search;
    }
    
    public String getItemType() {
        return itemType;
    }
    
    public void setItemType(String itemType) {
        this.itemType = itemType;
    }
    
    public String getRarity() {
        return rarity;
    }
    
    public void setRarity(String rarity) {
        this.rarity = rarity;
    }
    
    public String getItemset() {
        return itemset;
    }
    
    public void setItemset(String itemset) {
        this.itemset = itemset;
    }
    
    public String getExterior() {
        return exterior;
    }
    
    public void setExterior(String exterior) {
        this.exterior = exterior;
    }
    
    public String getWeapon() {
        return weapon;
    }
    
    public void setWeapon(String weapon) {
        this.weapon = weapon;
    }
    
    public String getHasSticker() {
        return hasSticker;
    }
    
    public void setHasSticker(String hasSticker) {
        this.hasSticker = hasSticker;
    }
    
    public String getHasCharm() {
        return hasCharm;
    }
    
    public void setHasCharm(String hasCharm) {
        this.hasCharm = hasCharm;
    }
    
    public String getHasStatTrak() {
        return hasStatTrak;
    }
    
    public void setHasStatTrak(String hasStatTrak) {
        this.hasStatTrak = hasStatTrak;
    }
    
    public String getIsSouvenir() {
        return isSouvenir;
    }
    
    public void setIsSouvenir(String isSouvenir) {
        this.isSouvenir = isSouvenir;
    }
    
    public String getIsInstant() {
        return isInstant;
    }
    
    public void setIsInstant(String isInstant) {
        this.isInstant = isInstant;
    }
    
    public String getPriceMin() {
        return priceMin;
    }
    
    public void setPriceMin(String priceMin) {
        this.priceMin = priceMin;
    }
    
    public String getPriceMax() {
        return priceMax;
    }
    
    public void setPriceMax(String priceMax) {
        this.priceMax = priceMax;
    }
    
    public String getPage() {
        return page;
    }
    
    public void setPage(String page) {
        this.page = page;
    }
    
    public String getLimit() {
        return limit;
    }
    
    public void setLimit(String limit) {
        this.limit = limit;
    }
    
    public String getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}


