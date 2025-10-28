package com.dash.dash_analitics.controller;

import com.dash.dash_analitics.dto.ItemResponseDTO;
import com.dash.dash_analitics.dto.ItemSearchParams;
import com.dash.dash_analitics.service.ItemApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller REST para a API de itens
 */
@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "*")
public class ItemController {
    
    @Autowired
    private ItemApiService itemApiService;
    
    /**
     * Busca todos os itens
     */
    @GetMapping
    public ResponseEntity<ItemResponseDTO> getAllItems() {
        ItemResponseDTO response = itemApiService.getAllItems();
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca itens por página
     */
    @GetMapping("/page/{page}")
    public ResponseEntity<ItemResponseDTO> getItemsByPage(@PathVariable int page) {
        ItemResponseDTO response = itemApiService.getItemsByPage(page);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca itens por termo
     */
    @GetMapping("/search")
    public ResponseEntity<ItemResponseDTO> searchItems(@RequestParam String q) {
        ItemResponseDTO response = itemApiService.searchItemsByTerm(q);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca itens por tipo
     */
    @GetMapping("/type/{itemType}")
    public ResponseEntity<ItemResponseDTO> getItemsByType(@PathVariable String itemType) {
        ItemResponseDTO response = itemApiService.searchItemsByType(itemType);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca itens por raridade
     */
    @GetMapping("/rarity/{rarity}")
    public ResponseEntity<ItemResponseDTO> getItemsByRarity(@PathVariable String rarity) {
        ItemResponseDTO response = itemApiService.searchItemsByRarity(rarity);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca itens por arma
     */
    @GetMapping("/weapon/{weapon}")
    public ResponseEntity<ItemResponseDTO> getItemsByWeapon(@PathVariable String weapon) {
        ItemResponseDTO response = itemApiService.searchItemsByWeapon(weapon);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca itens por faixa de preço
     */
    @GetMapping("/price")
    public ResponseEntity<ItemResponseDTO> getItemsByPriceRange(
            @RequestParam(required = false) String min,
            @RequestParam(required = false) String max) {
        ItemResponseDTO response = itemApiService.searchItemsByPriceRange(min, max);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca itens StatTrak
     */
    @GetMapping("/stattrak")
    public ResponseEntity<ItemResponseDTO> getStatTrakItems() {
        ItemResponseDTO response = itemApiService.searchStatTrakItems();
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca itens com adesivos
     */
    @GetMapping("/stickers")
    public ResponseEntity<ItemResponseDTO> getItemsWithStickers() {
        ItemResponseDTO response = itemApiService.searchItemsWithStickers();
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca itens lembrança
     */
    @GetMapping("/souvenir")
    public ResponseEntity<ItemResponseDTO> getSouvenirItems() {
        ItemResponseDTO response = itemApiService.searchSouvenirItems();
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca avançada com múltiplos parâmetros
     */
    @PostMapping("/search/advanced")
    public ResponseEntity<ItemResponseDTO> searchItemsAdvanced(@RequestBody ItemSearchParams params) {
        ItemResponseDTO response = itemApiService.searchItems(params);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca com parâmetros de query
     */
    @GetMapping("/search/params")
    public ResponseEntity<ItemResponseDTO> searchWithParams(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String itemType,
            @RequestParam(required = false) String rarity,
            @RequestParam(required = false) String itemset,
            @RequestParam(required = false) String exterior,
            @RequestParam(required = false) String weapon,
            @RequestParam(required = false) String hasSticker,
            @RequestParam(required = false) String hasCharm,
            @RequestParam(required = false) String hasStatTrak,
            @RequestParam(required = false) String isSouvenir,
            @RequestParam(required = false) String isInstant,
            @RequestParam(required = false) String priceMin,
            @RequestParam(required = false) String priceMax,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "36") int limit) {
        
        ItemSearchParams params = ItemSearchParams.builder()
                .search(search != null ? search : "")
                .itemType(itemType != null ? itemType : "")
                .rarity(rarity != null ? rarity : "")
                .itemset(itemset != null ? itemset : "")
                .exterior(exterior != null ? exterior : "")
                .weapon(weapon != null ? weapon : "")
                .hasSticker(hasSticker != null ? hasSticker : "")
                .hasCharm(hasCharm != null ? hasCharm : "")
                .hasStatTrak(hasStatTrak != null ? hasStatTrak : "")
                .isSouvenir(isSouvenir != null ? isSouvenir : "")
                .isInstant(isInstant != null ? isInstant : "")
                .priceMin(priceMin != null ? priceMin : "")
                .priceMax(priceMax != null ? priceMax : "")
                .page(page)
                .limit(limit);
        
        ItemResponseDTO response = itemApiService.searchItems(params);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtém estatísticas dos itens
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getItemStatistics() {
        ItemResponseDTO response = itemApiService.getAllItems();
        Map<String, Object> stats = itemApiService.getItemStatistics(response);
        return ResponseEntity.ok(stats);
    }
}


