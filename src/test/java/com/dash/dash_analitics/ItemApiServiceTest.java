package com.dash.dash_analitics;

import com.dash.dash_analitics.dto.ItemResponseDTO;
import com.dash.dash_analitics.dto.ItemSearchParams;
import com.dash.dash_analitics.service.ItemApiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para o ItemApiService
 */
@SpringBootTest
public class ItemApiServiceTest {
    
    @Autowired
    private ItemApiService itemApiService;
    
    @Test
    public void testGetAllItems() {
        ItemResponseDTO response = itemApiService.getAllItems();
        
        assertNotNull(response);
        assertNotNull(response.getResults());
        assertTrue(response.getCount() > 0);
        assertTrue(response.getPage() >= 1);
        assertTrue(response.getLimit() > 0);
    }
    
    @Test
    public void testSearchItemsByTerm() {
        ItemResponseDTO response = itemApiService.searchItemsByTerm("AK-47");
        
        assertNotNull(response);
        assertNotNull(response.getResults());
        
        // Verificar se pelo menos um item contém "AK-47" no nome
        boolean hasAk47 = response.getResults().stream()
                .anyMatch(item -> item.getName() != null && item.getName().contains("AK-47"));
        
        assertTrue(hasAk47, "Deveria encontrar pelo menos um item AK-47");
    }
    
    @Test
    public void testSearchItemsByType() {
        ItemResponseDTO response = itemApiService.searchItemsByType("Rifle");
        
        assertNotNull(response);
        assertNotNull(response.getResults());
        
        // Verificar se todos os itens são do tipo Rifle
        boolean allRifles = response.getResults().stream()
                .allMatch(item -> "Rifle".equals(item.getItemType()));
        
        assertTrue(allRifles, "Todos os itens deveriam ser do tipo Rifle");
    }
    
    @Test
    public void testSearchItemsByPriceRange() {
        ItemResponseDTO response = itemApiService.searchItemsByPriceRange("10", "50");
        
        assertNotNull(response);
        assertNotNull(response.getResults());
        
        // Verificar se todos os itens estão na faixa de preço
        boolean allInRange = response.getResults().stream()
                .filter(item -> item.getPrice() != null)
                .allMatch(item -> item.getPrice() >= 10.0 && item.getPrice() <= 50.0);
        
        assertTrue(allInRange, "Todos os itens deveriam estar na faixa de preço $10-$50");
    }
    
    @Test
    public void testSearchStatTrakItems() {
        ItemResponseDTO response = itemApiService.searchStatTrakItems();
        
        assertNotNull(response);
        assertNotNull(response.getResults());
        
        // Verificar se todos os itens são StatTrak
        boolean allStatTrak = response.getResults().stream()
                .allMatch(item -> item.getName() != null && item.getName().contains("StatTrak"));
        
        assertTrue(allStatTrak, "Todos os itens deveriam ser StatTrak");
    }
    
    @Test
    public void testSearchItemsWithCustomParams() {
        ItemSearchParams params = ItemSearchParams.builder()
                .search("AWP")
                .itemType("Rifle")
                .priceMin("50")
                .priceMax("200")
                .page(1)
                .limit(10)
                .build();
        
        ItemResponseDTO response = itemApiService.searchItems(params);
        
        assertNotNull(response);
        assertNotNull(response.getResults());
        assertTrue(response.getResults().size() <= 10);
        
        // Verificar se todos os itens contêm "AWP" no nome
        boolean allAWP = response.getResults().stream()
                .allMatch(item -> item.getName() != null && item.getName().contains("AWP"));
        
        assertTrue(allAWP, "Todos os itens deveriam conter 'AWP' no nome");
    }
    
    @Test
    public void testGetItemStatistics() {
        ItemResponseDTO response = itemApiService.getAllItems();
        var stats = itemApiService.getItemStatistics(response);
        
        assertNotNull(stats);
        assertTrue(stats.containsKey("totalItems"));
        assertTrue(stats.containsKey("totalPrice"));
        assertTrue(stats.containsKey("averagePrice"));
        assertTrue(stats.containsKey("itemsWithStickers"));
        assertTrue(stats.containsKey("statTrakItems"));
        
        assertTrue((Integer) stats.get("totalItems") > 0);
    }
    
    @Test
    public void testPagination() {
        ItemResponseDTO page1 = itemApiService.getItemsByPage(1);
        ItemResponseDTO page2 = itemApiService.getItemsByPage(2);
        
        assertNotNull(page1);
        assertNotNull(page2);
        assertNotNull(page1.getResults());
        assertNotNull(page2.getResults());
        
        assertEquals(1, page1.getPage());
        assertEquals(2, page2.getPage());
        
        // Verificar se as páginas têm itens diferentes
        if (!page1.getResults().isEmpty() && !page2.getResults().isEmpty()) {
            String firstItemPage1 = page1.getResults().get(0).getId();
            String firstItemPage2 = page2.getResults().get(0).getId();
            
            assertNotEquals(firstItemPage1, firstItemPage2, 
                "Os itens da página 1 e 2 deveriam ser diferentes");
        }
    }
}


