package com.dash.dash_analitics.example;

import com.dash.dash_analitics.dto.ItemResponseDTO;
import com.dash.dash_analitics.dto.ItemSearchParams;
import com.dash.dash_analitics.service.ItemApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Exemplo de uso do ItemApiService
 */
@Component
public class ItemServiceExample {
    
    @Autowired
    private ItemApiService itemApiService;
    
    /**
     * Exemplo básico de busca
     */
    public void basicSearchExample() {
        System.out.println("=== Exemplo de Busca Básica ===");
        
        // Buscar todos os itens
        ItemResponseDTO allItems = itemApiService.getAllItems();
        System.out.println("Total de itens encontrados: " + allItems.getCount());
        System.out.println("Itens na página atual: " + allItems.getResults().size());
        
        // Buscar por termo
        ItemResponseDTO searchResults = itemApiService.searchItemsByTerm("AK-47");
        System.out.println("Itens com 'AK-47': " + searchResults.getResults().size());
        
        // Buscar por tipo
        ItemResponseDTO rifles = itemApiService.searchItemsByType("Rifle");
        System.out.println("Rifles encontrados: " + rifles.getResults().size());
    }
    
    /**
     * Exemplo de busca avançada
     */
    public void advancedSearchExample() {
        System.out.println("\n=== Exemplo de Busca Avançada ===");
        
        // Buscar rifles StatTrak com desconto
        ItemResponseDTO statTrakRifles = itemApiService.searchItemsAdvanced(
            "",           // search
            "Rifle",      // itemType
            "",           // rarity
            "",           // weapon
            "10",         // priceMin
            "100",        // priceMax
            true,         // hasStatTrak
            false,        // hasStickers
            false,        // isSouvenir
            1,            // page
            20            // limit
        );
        
        System.out.println("Rifles StatTrak entre $10-$100: " + statTrakRifles.getResults().size());
        
        // Buscar facas com adesivos
        ItemResponseDTO knivesWithStickers = itemApiService.searchItemsAdvanced(
            "",           // search
            "Faca",       // itemType
            "",           // rarity
            "",           // weapon
            "",           // priceMin
            "",           // priceMax
            false,        // hasStatTrak
            true,         // hasStickers
            false,        // isSouvenir
            1,            // page
            10            // limit
        );
        
        System.out.println("Facas com adesivos: " + knivesWithStickers.getResults().size());
    }
    
    /**
     * Exemplo de busca com parâmetros customizados
     */
    public void customSearchExample() {
        System.out.println("\n=== Exemplo de Busca Customizada ===");
        
        // Usando o builder pattern
        ItemSearchParams params = ItemSearchParams.builder()
                .search("AWP")
                .itemType("Rifle")
                .rarity("Oculto")
                .priceMin("50")
                .priceMax("500")
                .hasStatTrak("true")
                .page(1)
                .limit(10);
        
        ItemResponseDTO response = itemApiService.searchItems(params);
        System.out.println("AWPs StatTrak Ocultas entre $50-$500: " + response.getResults().size());
        
        // Exibir alguns resultados
        response.getResults().forEach(item -> {
            System.out.println("- " + item.getName() + " - $" + item.getPrice() + 
                             " (Desconto: " + item.getDiscount() + "%)");
        });
    }
    
    /**
     * Exemplo de análise de dados
     */
    public void dataAnalysisExample() {
        System.out.println("\n=== Exemplo de Análise de Dados ===");
        
        // Buscar itens com desconto
        ItemResponseDTO discountedItems = itemApiService.searchItemsByPriceRange("1", "50");
        
        // Obter estatísticas
        Map<String, Object> stats = itemApiService.getItemStatistics(discountedItems);
        
        System.out.println("Estatísticas dos itens com desconto:");
        System.out.println("- Total de itens: " + stats.get("totalItems"));
        System.out.println("- Preço total: $" + stats.get("totalPrice"));
        System.out.println("- Preço médio: $" + stats.get("averagePrice"));
        System.out.println("- Itens com adesivos: " + stats.get("itemsWithStickers"));
        System.out.println("- Itens StatTrak: " + stats.get("statTrakItems"));
        
        // Análise de descontos
        long highDiscountItems = discountedItems.getResults().stream()
                .filter(item -> item.getDiscount() != null && item.getDiscount() > 30)
                .count();
        
        System.out.println("- Itens com desconto > 30%: " + highDiscountItems);
    }
    
    /**
     * Exemplo de busca por páginas
     */
    public void paginationExample() {
        System.out.println("\n=== Exemplo de Paginação ===");
        
        // Buscar primeira página
        ItemResponseDTO page1 = itemApiService.getItemsByPage(1);
        System.out.println("Página 1 - Itens: " + page1.getResults().size());
        
        // Buscar segunda página
        ItemResponseDTO page2 = itemApiService.getItemsByPage(2);
        System.out.println("Página 2 - Itens: " + page2.getResults().size());
        
        // Verificar se há mais páginas
        int totalPages = (int) Math.ceil((double) page1.getCount() / page1.getLimit());
        System.out.println("Total de páginas disponíveis: " + totalPages);
    }
    
    /**
     * Exemplo de busca de itens específicos
     */
    public void specificSearchExample() {
        System.out.println("\n=== Exemplo de Busca Específica ===");
        
        // Buscar apenas itens StatTrak
        ItemResponseDTO statTrakItems = itemApiService.searchStatTrakItems();
        System.out.println("Itens StatTrak: " + statTrakItems.getResults().size());
        
        // Buscar apenas itens com adesivos
        ItemResponseDTO itemsWithStickers = itemApiService.searchItemsWithStickers();
        System.out.println("Itens com adesivos: " + itemsWithStickers.getResults().size());
        
        // Buscar apenas itens lembrança
        ItemResponseDTO souvenirItems = itemApiService.searchSouvenirItems();
        System.out.println("Itens lembrança: " + souvenirItems.getResults().size());
        
        // Buscar facas específicas
        ItemResponseDTO knives = itemApiService.searchItemsByWeapon("Faca");
        System.out.println("Facas: " + knives.getResults().size());
    }
    
    /**
     * Executa todos os exemplos
     */
    public void runAllExamples() {
        try {
            basicSearchExample();
            advancedSearchExample();
            customSearchExample();
            dataAnalysisExample();
            paginationExample();
            specificSearchExample();
        } catch (Exception e) {
            System.err.println("Erro ao executar exemplos: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


