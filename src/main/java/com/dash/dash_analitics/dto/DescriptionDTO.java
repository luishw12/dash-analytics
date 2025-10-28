package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para representar descrições dos itens
 */
public class DescriptionDTO {
    
    @JsonProperty("type")
    private String type;
    
    @JsonProperty("value")
    private String value;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("color")
    private String color;
    
    // Construtores
    public DescriptionDTO() {}
    
    public DescriptionDTO(String type, String value, String name, String color) {
        this.type = type;
        this.value = value;
        this.name = name;
        this.color = color;
    }
    
    // Getters e Setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getValue() {
        return value;
    }
    
    public void setValue(String value) {
        this.value = value;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
}

