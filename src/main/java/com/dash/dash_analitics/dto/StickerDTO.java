package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para representar adesivos dos itens
 */
public class StickerDTO {
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("image")
    private String image;
    
    // Construtores
    public StickerDTO() {}
    
    public StickerDTO(String name, String image) {
        this.name = name;
        this.image = image;
    }
    
    // Getters e Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getImage() {
        return image;
    }
    
    public void setImage(String image) {
        this.image = image;
    }
}

