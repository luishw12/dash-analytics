package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO para representar um item individual
 */
public class ItemDTO {
    
    @JsonProperty("_id")
    private String id;
    
    @JsonProperty("user")
    private String user;
    
    @JsonProperty("bot")
    private BotDTO bot;
    
    @JsonProperty("appID")
    private Integer appID;
    
    @JsonProperty("contextID")
    private Integer contextID;
    
    @JsonProperty("assetid")
    private String assetid;
    
    @JsonProperty("icon_url")
    private String iconUrl;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("market_hash_name")
    private String marketHashName;
    
    @JsonProperty("type")
    private String type;
    
    @JsonProperty("color")
    private String color;
    
    @JsonProperty("rarity")
    private String rarity;
    
    @JsonProperty("item_type")
    private String itemType;
    
    @JsonProperty("weapon")
    private String weapon;
    
    @JsonProperty("itemset")
    private String itemset;
    
    @JsonProperty("quality")
    private String quality;
    
    @JsonProperty("exterior")
    private String exterior;
    
    @JsonProperty("descriptions")
    private List<DescriptionDTO> descriptions;
    
    @JsonProperty("actions")
    private List<ActionDTO> actions;
    
    @JsonProperty("stickers")
    private List<StickerDTO> stickers;
    
    @JsonProperty("wear_data")
    private WearDataDTO wearData;
    
    @JsonProperty("listed")
    private Boolean listed;
    
    @JsonProperty("price")
    private Double price;
    
    @JsonProperty("steamPrice")
    private Double steamPrice;
    
    @JsonProperty("discount")
    private Integer discount;
    
    @JsonProperty("availableAt")
    private String availableAt;
    
    @JsonProperty("__v")
    private Integer version;
    
    @JsonProperty("bumpedAt")
    private String bumpedAt;
    
    @JsonProperty("charm")
    private CharmDTO charm;
    
    // Construtores
    public ItemDTO() {}
    
    // Getters e Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUser() {
        return user;
    }
    
    public void setUser(String user) {
        this.user = user;
    }
    
    public BotDTO getBot() {
        return bot;
    }
    
    public void setBot(BotDTO bot) {
        this.bot = bot;
    }
    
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
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public String getRarity() {
        return rarity;
    }
    
    public void setRarity(String rarity) {
        this.rarity = rarity;
    }
    
    public String getItemType() {
        return itemType;
    }
    
    public void setItemType(String itemType) {
        this.itemType = itemType;
    }
    
    public String getWeapon() {
        return weapon;
    }
    
    public void setWeapon(String weapon) {
        this.weapon = weapon;
    }
    
    public String getItemset() {
        return itemset;
    }
    
    public void setItemset(String itemset) {
        this.itemset = itemset;
    }
    
    public String getQuality() {
        return quality;
    }
    
    public void setQuality(String quality) {
        this.quality = quality;
    }
    
    public String getExterior() {
        return exterior;
    }
    
    public void setExterior(String exterior) {
        this.exterior = exterior;
    }
    
    public List<DescriptionDTO> getDescriptions() {
        return descriptions;
    }
    
    public void setDescriptions(List<DescriptionDTO> descriptions) {
        this.descriptions = descriptions;
    }
    
    public List<ActionDTO> getActions() {
        return actions;
    }
    
    public void setActions(List<ActionDTO> actions) {
        this.actions = actions;
    }
    
    public List<StickerDTO> getStickers() {
        return stickers;
    }
    
    public void setStickers(List<StickerDTO> stickers) {
        this.stickers = stickers;
    }
    
    public WearDataDTO getWearData() {
        return wearData;
    }
    
    public void setWearData(WearDataDTO wearData) {
        this.wearData = wearData;
    }
    
    public Boolean getListed() {
        return listed;
    }
    
    public void setListed(Boolean listed) {
        this.listed = listed;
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
    
    public Integer getDiscount() {
        return discount;
    }
    
    public void setDiscount(Integer discount) {
        this.discount = discount;
    }
    
    public String getAvailableAt() {
        return availableAt;
    }
    
    public void setAvailableAt(String availableAt) {
        this.availableAt = availableAt;
    }
    
    public Integer getVersion() {
        return version;
    }
    
    public void setVersion(Integer version) {
        this.version = version;
    }
    
    public String getBumpedAt() {
        return bumpedAt;
    }
    
    public void setBumpedAt(String bumpedAt) {
        this.bumpedAt = bumpedAt;
    }
    
    public CharmDTO getCharm() {
        return charm;
    }
    
    public void setCharm(CharmDTO charm) {
        this.charm = charm;
    }
}

