package com.dash.dash_analitics.service;

import com.dash.dash_analitics.config.ApiConfig;
import com.dash.dash_analitics.dto.ItemResponseDTO;
import com.dash.dash_analitics.dto.ItemSearchParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * Service para consumir a API de itens do DashSkins
 */
@Service
public class ItemApiService {
    
    private final RestTemplate restTemplate;
    private final ApiConfig apiConfig;
    
    private static final String DEALS_ENDPOINT = "/api/listing/deals";
    
    @Autowired
    public ItemApiService(RestTemplate restTemplate, ApiConfig apiConfig) {
        this.restTemplate = restTemplate;
        this.apiConfig = apiConfig;
    }
    
    /**
     * Busca itens com parâmetros customizáveis
     */
    public ItemResponseDTO searchItems(ItemSearchParams params) {
        URI uri = buildUri(params);
        return restTemplate.getForObject(uri, ItemResponseDTO.class);
    }
    
    /**
     * Busca todos os itens (primeira página)
     */
    public ItemResponseDTO getAllItems() {
        return searchItems(new ItemSearchParams());
    }
    
    /**
     * Busca itens por página específica
     */
    public ItemResponseDTO getItemsByPage(int page) {
        return searchItems(new ItemSearchParams(page, 36));
    }
    
    /**
     * Busca itens por termo de pesquisa
     */
    public ItemResponseDTO searchItemsByTerm(String searchTerm) {
        return searchItems(ItemSearchParams.builder().search(searchTerm));
    }
    
    /**
     * Busca itens por tipo
     */
    public ItemResponseDTO searchItemsByType(String itemType) {
        return searchItems(ItemSearchParams.builder().itemType(itemType));
    }
    
    /**
     * Busca itens por raridade
     */
    public ItemResponseDTO searchItemsByRarity(String rarity) {
        return searchItems(ItemSearchParams.builder().rarity(rarity));
    }
    
    /**
     * Busca itens por arma
     */
    public ItemResponseDTO searchItemsByWeapon(String weapon) {
        return searchItems(ItemSearchParams.builder().weapon(weapon));
    }
    
    /**
     * Busca itens por faixa de preço
     */
    public ItemResponseDTO searchItemsByPriceRange(String priceMin, String priceMax) {
        return searchItems(ItemSearchParams.builder()
                .priceMin(priceMin)
                .priceMax(priceMax));
    }
    
    /**
     * Busca itens com StatTrak
     */
    public ItemResponseDTO searchStatTrakItems() {
        return searchItems(ItemSearchParams.builder().hasStatTrak("true"));
    }
    
    /**
     * Busca itens com adesivos
     */
    public ItemResponseDTO searchItemsWithStickers() {
        return searchItems(ItemSearchParams.builder().hasSticker("true"));
    }
    
    /**
     * Busca itens lembrança (Souvenir)
     */
    public ItemResponseDTO searchSouvenirItems() {
        return searchItems(ItemSearchParams.builder().isSouvenir("true"));
    }
    
    /**
     * Busca itens com desconto mínimo
     */
    public ItemResponseDTO searchItemsWithDiscount(int minDiscount) {
        // Esta é uma busca customizada que pode ser implementada
        // filtrando os resultados após a busca
        ItemResponseDTO response = searchItems(new ItemSearchParams());
        return filterItemsByDiscount(response, minDiscount);
    }
    
    /**
     * Busca deals/promoções (itens em destaque)
     */
    public ItemResponseDTO getDeals() {
        String baseUrl = apiConfig.getBaseUrl() + DEALS_ENDPOINT;
        return restTemplate.getForObject(baseUrl, ItemResponseDTO.class);
    }
    
    /**
     * Busca deals com limite específico
     */
    public ItemResponseDTO getDeals(int limit) {
        String baseUrl = apiConfig.getBaseUrl() + DEALS_ENDPOINT;
        String url = baseUrl + "?limit=" + limit;
        return restTemplate.getForObject(url, ItemResponseDTO.class);
    }
    
    /**
     * Busca as skins mais recentes/populares para análise
     */
    public ItemResponseDTO getRecentSkinsForAnalysis(int limit) {
        // Primeiro tenta buscar deals
        try {
            ItemResponseDTO dealsResponse = getDeals(limit);
            if (dealsResponse != null && dealsResponse.getResults() != null && !dealsResponse.getResults().isEmpty()) {
                return dealsResponse;
            }
        } catch (Exception e) {
            // Se deals falhar, busca itens gerais
        }
        
        // Fallback: busca itens gerais ordenados por popularidade
        return searchItems(ItemSearchParams.builder()
                .page(1)
                .limit(limit)
                .sortBy("popularity") // Assumindo que a API suporta ordenação
                .build());
    }
    
    /**
     * Busca itens por múltiplos critérios
     */
    public ItemResponseDTO searchItemsAdvanced(String search, String itemType, String rarity, 
                                             String weapon, String priceMin, String priceMax, 
                                             boolean hasStatTrak, boolean hasStickers, 
                                             boolean isSouvenir, int page, int limit) {
        ItemSearchParams params = ItemSearchParams.builder()
                .search(search)
                .itemType(itemType)
                .rarity(rarity)
                .weapon(weapon)
                .priceMin(priceMin)
                .priceMax(priceMax)
                .hasStatTrak(hasStatTrak ? "true" : "")
                .hasSticker(hasStickers ? "true" : "")
                .isSouvenir(isSouvenir ? "true" : "")
                .page(page)
                .limit(limit);
        
        return searchItems(params);
    }
    
    /**
     * Constrói a URI com os parâmetros de busca
     */
    private URI buildUri(ItemSearchParams params) {
        String baseUrl = apiConfig.getBaseUrl() + DEALS_ENDPOINT;
        
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("search", params.getSearch());
        queryParams.put("item_type", params.getItemType());
        queryParams.put("rarity", params.getRarity());
        queryParams.put("itemset", params.getItemset());
        queryParams.put("exterior", params.getExterior());
        queryParams.put("weapon", params.getWeapon());
        queryParams.put("has_sticker", params.getHasSticker());
        queryParams.put("has_charm", params.getHasCharm());
        queryParams.put("has_stattrak", params.getHasStatTrak());
        queryParams.put("is_souvenir", params.getIsSouvenir());
        queryParams.put("is_instant", params.getIsInstant());
        queryParams.put("price_min", params.getPriceMin());
        queryParams.put("price_max", params.getPriceMax());
        queryParams.put("page", params.getPage().toString());
        queryParams.put("limit", params.getLimit().toString());
        queryParams.put("sort_by", params.getSortBy());
        queryParams.put("t", params.getTimestamp().toString());
        
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl);
        
        queryParams.forEach(builder::queryParam);
        
        return builder.build().toUri();
    }
    
    /**
     * Filtra itens por desconto mínimo (método auxiliar)
     */
    private ItemResponseDTO filterItemsByDiscount(ItemResponseDTO response, int minDiscount) {
        if (response.getResults() != null) {
            response.getResults().removeIf(item -> 
                item.getDiscount() == null || item.getDiscount() < minDiscount
            );
        }
        return response;
    }
    
    /**
     * Obtém estatísticas dos itens
     */
    public Map<String, Object> getItemStatistics(ItemResponseDTO response) {
        Map<String, Object> stats = new HashMap<>();
        
        if (response.getResults() != null) {
            int totalItems = response.getResults().size();
            double totalPrice = response.getResults().stream()
                    .filter(item -> item.getPrice() != null)
                    .mapToDouble(item -> item.getPrice())
                    .sum();
            
            double averagePrice = response.getResults().stream()
                    .filter(item -> item.getPrice() != null)
                    .mapToDouble(item -> item.getPrice())
                    .average()
                    .orElse(0.0);
            
            long itemsWithStickers = response.getResults().stream()
                    .filter(item -> item.getStickers() != null && !item.getStickers().isEmpty())
                    .count();
            
            long statTrakItems = response.getResults().stream()
                    .filter(item -> item.getName() != null && item.getName().contains("StatTrak"))
                    .count();
            
            stats.put("totalItems", totalItems);
            stats.put("totalPrice", totalPrice);
            stats.put("averagePrice", averagePrice);
            stats.put("itemsWithStickers", itemsWithStickers);
            stats.put("statTrakItems", statTrakItems);
        }
        
        return stats;
    }
}
