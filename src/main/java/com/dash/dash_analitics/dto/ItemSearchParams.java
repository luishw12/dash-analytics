package com.dash.dash_analitics.dto;

/**
 * Classe para representar os parâmetros de busca da API de itens
 */
public class ItemSearchParams {
    
    private String search = "";
    private String itemType = "";
    private String rarity = "";
    private String itemset = "";
    private String exterior = "";
    private String weapon = "";
    private String hasSticker = "";
    private String hasCharm = "";
    private String hasStatTrak = "";
    private String isSouvenir = "";
    private String isInstant = "";
    private String priceMin = "";
    private String priceMax = "";
    private Integer page = 1;
    private Integer limit = 36;
    private String sortBy = "";
    private Long timestamp = System.currentTimeMillis();
    
    // Construtores
    public ItemSearchParams() {}
    
    public ItemSearchParams(Integer page, Integer limit) {
        this.page = page;
        this.limit = limit;
    }
    
    // Builder pattern
    public static ItemSearchParams builder() {
        return new ItemSearchParams();
    }
    
    public ItemSearchParams search(String search) {
        this.search = search;
        return this;
    }
    
    public ItemSearchParams itemType(String itemType) {
        this.itemType = itemType;
        return this;
    }
    
    public ItemSearchParams rarity(String rarity) {
        this.rarity = rarity;
        return this;
    }
    
    public ItemSearchParams itemset(String itemset) {
        this.itemset = itemset;
        return this;
    }
    
    public ItemSearchParams exterior(String exterior) {
        this.exterior = exterior;
        return this;
    }
    
    public ItemSearchParams weapon(String weapon) {
        this.weapon = weapon;
        return this;
    }
    
    public ItemSearchParams hasSticker(String hasSticker) {
        this.hasSticker = hasSticker;
        return this;
    }
    
    public ItemSearchParams hasCharm(String hasCharm) {
        this.hasCharm = hasCharm;
        return this;
    }
    
    public ItemSearchParams hasStatTrak(String hasStatTrak) {
        this.hasStatTrak = hasStatTrak;
        return this;
    }
    
    public ItemSearchParams isSouvenir(String isSouvenir) {
        this.isSouvenir = isSouvenir;
        return this;
    }
    
    public ItemSearchParams isInstant(String isInstant) {
        this.isInstant = isInstant;
        return this;
    }
    
    public ItemSearchParams priceMin(String priceMin) {
        this.priceMin = priceMin;
        return this;
    }
    
    public ItemSearchParams priceMax(String priceMax) {
        this.priceMax = priceMax;
        return this;
    }
    
    public ItemSearchParams page(Integer page) {
        this.page = page;
        return this;
    }
    
    public ItemSearchParams limit(Integer limit) {
        this.limit = limit;
        return this;
    }
    
    public ItemSearchParams sortBy(String sortBy) {
        this.sortBy = sortBy;
        return this;
    }
    
    public ItemSearchParams timestamp(Long timestamp) {
        this.timestamp = timestamp;
        return this;
    }
    
    public ItemSearchParams build() {
        return this;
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
    
    public Integer getPage() {
        return page;
    }
    
    public void setPage(Integer page) {
        this.page = page;
    }
    
    public Integer getLimit() {
        return limit;
    }
    
    public void setLimit(Integer limit) {
        this.limit = limit;
    }
    
    public String getSortBy() {
        return sortBy;
    }
    
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }
    
    public Long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return "ItemSearchParams{" +
                "search='" + search + '\'' +
                ", itemType='" + itemType + '\'' +
                ", rarity='" + rarity + '\'' +
                ", itemset='" + itemset + '\'' +
                ", exterior='" + exterior + '\'' +
                ", weapon='" + weapon + '\'' +
                ", hasSticker='" + hasSticker + '\'' +
                ", hasCharm='" + hasCharm + '\'' +
                ", hasStatTrak='" + hasStatTrak + '\'' +
                ", isSouvenir='" + isSouvenir + '\'' +
                ", isInstant='" + isInstant + '\'' +
                ", priceMin='" + priceMin + '\'' +
                ", priceMax='" + priceMax + '\'' +
                ", page=" + page +
                ", limit=" + limit +
                ", timestamp=" + timestamp +
                '}';
    }
}
