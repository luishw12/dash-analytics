package com.dash.dash_analitics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO principal para o response da API de itens
 */
public class ItemResponseDTO {
    
    @JsonProperty("results")
    private List<ItemDTO> results;
    
    @JsonProperty("count")
    private Integer count;
    
    @JsonProperty("page")
    private Integer page;
    
    @JsonProperty("limit")
    private Integer limit;
    
    @JsonProperty("query")
    private QueryDTO query;
    
    // Construtores
    public ItemResponseDTO() {}
    
    public ItemResponseDTO(List<ItemDTO> results, Integer count, Integer page, Integer limit, QueryDTO query) {
        this.results = results;
        this.count = count;
        this.page = page;
        this.limit = limit;
        this.query = query;
    }
    
    // Getters e Setters
    public List<ItemDTO> getResults() {
        return results;
    }
    
    public void setResults(List<ItemDTO> results) {
        this.results = results;
    }
    
    public Integer getCount() {
        return count;
    }
    
    public void setCount(Integer count) {
        this.count = count;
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
    
    public QueryDTO getQuery() {
        return query;
    }
    
    public void setQuery(QueryDTO query) {
        this.query = query;
    }
}

