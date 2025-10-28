package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para representar ações disponíveis para os itens
 */
public class ActionDTO {
    
    @JsonProperty("type")
    private String type;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("link")
    private String link;
    
    // Construtores
    public ActionDTO() {}
    
    public ActionDTO(String type, String name, String link) {
        this.type = type;
        this.name = name;
        this.link = link;
    }
    
    // Getters e Setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getLink() {
        return link;
    }
    
    public void setLink(String link) {
        this.link = link;
    }
}

