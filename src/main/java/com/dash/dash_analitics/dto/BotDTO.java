package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para representar informações do bot
 */
public class BotDTO {
    
    @JsonProperty("_id")
    private String id;
    
    @JsonProperty("steamID64")
    private String steamID64;
    
    // Construtores
    public BotDTO() {}
    
    public BotDTO(String id, String steamID64) {
        this.id = id;
        this.steamID64 = steamID64;
    }
    
    // Getters e Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getSteamID64() {
        return steamID64;
    }
    
    public void setSteamID64(String steamID64) {
        this.steamID64 = steamID64;
    }
}

