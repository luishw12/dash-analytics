# Service para API de Itens DashSkins

Este diretório contém o service para consumir a API de itens do DashSkins com funcionalidades avançadas de busca e filtros.

## Componentes

### 1. ItemApiService
Service principal que consome a API do DashSkins com os seguintes métodos:

#### Métodos de Busca Básica
- `getAllItems()` - Busca todos os itens (primeira página)
- `getItemsByPage(int page)` - Busca itens por página específica
- `searchItemsByTerm(String searchTerm)` - Busca por termo de pesquisa
- `searchItemsByType(String itemType)` - Busca por tipo de item
- `searchItemsByRarity(String rarity)` - Busca por raridade
- `searchItemsByWeapon(String weapon)` - Busca por arma
- `searchItemsByPriceRange(String priceMin, String priceMax)` - Busca por faixa de preço

#### Métodos de Busca Específica
- `searchStatTrakItems()` - Busca apenas itens StatTrak
- `searchItemsWithStickers()` - Busca itens com adesivos
- `searchSouvenirItems()` - Busca itens lembrança
- `searchItemsWithDiscount(int minDiscount)` - Busca itens com desconto mínimo

#### Métodos Avançados
- `searchItemsAdvanced(...)` - Busca com múltiplos critérios
- `searchItems(ItemSearchParams params)` - Busca com parâmetros customizados
- `getItemStatistics(ItemResponseDTO response)` - Obtém estatísticas dos itens

### 2. ItemSearchParams
Classe para construir parâmetros de busca com builder pattern:

```java
ItemSearchParams params = ItemSearchParams.builder()
    .search("AK-47")
    .itemType("Rifle")
    .rarity("Oculto")
    .priceMin("50")
    .priceMax("500")
    .hasStatTrak("true")
    .page(1)
    .limit(20)
    .build();
```

### 3. ApiConfig
Configuração da API com propriedades:
- `dashskins.api.base-url` - URL base da API
- `dashskins.api.timeout` - Timeout das requisições

## Endpoints REST

### GET /api/items
- Busca todos os itens

### GET /api/items/page/{page}
- Busca itens por página

### GET /api/items/search?q={term}
- Busca por termo

### GET /api/items/type/{itemType}
- Busca por tipo de item

### GET /api/items/rarity/{rarity}
- Busca por raridade

### GET /api/items/weapon/{weapon}
- Busca por arma

### GET /api/items/price?min={min}&max={max}
- Busca por faixa de preço

### GET /api/items/stattrak
- Busca itens StatTrak

### GET /api/items/stickers
- Busca itens com adesivos

### GET /api/items/souvenir
- Busca itens lembrança

### POST /api/items/search/advanced
- Busca avançada com body JSON

### GET /api/items/search/params
- Busca com parâmetros de query

### GET /api/items/stats
- Obtém estatísticas dos itens

## Exemplos de Uso

### Exemplo 1: Busca Básica
```java
@Autowired
private ItemApiService itemApiService;

// Buscar todos os itens
ItemResponseDTO response = itemApiService.getAllItems();

// Buscar por termo
ItemResponseDTO ak47s = itemApiService.searchItemsByTerm("AK-47");
```

### Exemplo 2: Busca Avançada
```java
// Buscar rifles StatTrak entre $10-$100
ItemResponseDTO response = itemApiService.searchItemsAdvanced(
    "", "Rifle", "", "", "10", "100", 
    true, false, false, 1, 20
);
```

### Exemplo 3: Busca Customizada
```java
ItemSearchParams params = ItemSearchParams.builder()
    .search("AWP")
    .itemType("Rifle")
    .rarity("Oculto")
    .priceMin("50")
    .priceMax("500")
    .hasStatTrak("true")
    .page(1)
    .limit(10)
    .build();

ItemResponseDTO response = itemApiService.searchItems(params);
```

### Exemplo 4: Análise de Dados
```java
ItemResponseDTO items = itemApiService.searchItemsByPriceRange("1", "50");
Map<String, Object> stats = itemApiService.getItemStatistics(items);

System.out.println("Total: " + stats.get("totalItems"));
System.out.println("Preço médio: $" + stats.get("averagePrice"));
```

## Configuração

Adicione as seguintes propriedades no `application.properties`:

```properties
dashskins.api.base-url=https://dashskins.com.br
dashskins.api.timeout=30000
```

## Tratamento de Erros

O service utiliza o RestTemplate do Spring que pode lançar exceções em caso de:
- Erro de conexão com a API
- Timeout de requisição
- Erro de deserialização JSON

Recomenda-se implementar tratamento de exceções adequado nos controllers ou usar try-catch nos métodos do service.


