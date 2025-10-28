# Service para Trade Records

Este service consome a API de trade records do DashSkins para obter informações detalhadas sobre o histórico de negociações de itens específicos.

## Funcionalidades

### 1. Busca de Trade Records
- **Por Item**: Busca trade records de um item específico
- **Múltiplos Itens**: Busca trade records de vários itens simultaneamente
- **Com Timestamp**: Permite especificar timestamp para cache busting

### 2. Análise de Dados
- **Estatísticas**: Calcula estatísticas dos trade records
- **Filtros**: Filtra por upgrades e reversables
- **Métricas**: Preços médios, ranges, contadores

## Endpoints da API

### GET /api/trade-records/item/{itemId}
Busca trade records de um item específico.

**Parâmetros:**
- `itemId` (path): ID do item
- `timestamp` (query, opcional): Timestamp para cache busting

**Exemplo:**
```
GET /api/trade-records/item/68f5512b90b4cb3fa30d8f83?timestamp=1761603204134
```

### GET /api/trade-records/item/{itemId}/custom
Busca trade records com parâmetros customizados.

**Parâmetros:**
- `itemId` (path): ID do item
- `timestamp` (query): Timestamp obrigatório

### GET /api/trade-records/items
Busca trade records de múltiplos itens.

**Parâmetros:**
- `itemIds` (query): Array de IDs dos itens
- `timestamp` (query, opcional): Timestamp para cache busting

**Exemplo:**
```
GET /api/trade-records/items?itemIds=68f5512b90b4cb3fa30d8f83,68f5512b90b4cb3fa30d8f84
```

### GET /api/trade-records/item/{itemId}/stats
Obtém estatísticas dos trade records de um item.

**Parâmetros:**
- `itemId` (path): ID do item
- `timestamp` (query, opcional): Timestamp para cache busting

**Retorno:**
```json
{
  "totalRecords": 50,
  "averagePrice": 750.5,
  "averageSteamPrice": 1000.2,
  "priceRange": {
    "min": 500.0,
    "max": 1200.0
  },
  "upgradeCount": 5,
  "reversableCount": 2
}
```

### GET /api/trade-records/item/{itemId}/filtered
Busca trade records com filtros específicos.

**Parâmetros:**
- `itemId` (path): ID do item
- `timestamp` (query): Timestamp obrigatório
- `upgrade` (query, opcional): Filtrar apenas upgrades
- `reversable` (query, opcional): Filtrar apenas reversables

## Exemplos de Uso

### Exemplo 1: Busca Básica
```java
@Autowired
private TradeRecordApiService tradeRecordApiService;

// Buscar trade records de um item
String itemId = "68f5512b90b4cb3fa30d8f83";
TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecords(itemId);

// Verificar resultados
if (response != null && response.getTradeRecord() != null) {
    System.out.println("Total de trade records: " + response.getTradeRecord().size());
}
```

### Exemplo 2: Busca com Timestamp
```java
// Buscar com timestamp específico
Long timestamp = System.currentTimeMillis();
TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecords(itemId, timestamp);
```

### Exemplo 3: Busca Múltipla
```java
// Buscar trade records de múltiplos itens
String[] itemIds = {"68f5512b90b4cb3fa30d8f83", "68f5512b90b4cb3fa30d8f84"};
Map<String, TradeRecordResponseDTO> results = tradeRecordApiService.getMultipleTradeRecords(itemIds);

// Processar resultados
results.forEach((id, response) -> {
    if (response != null && response.getTradeRecord() != null) {
        System.out.println("Item " + id + ": " + response.getTradeRecord().size() + " records");
    }
});
```

### Exemplo 4: Análise de Estatísticas
```java
// Obter estatísticas
TradeRecordResponseDTO response = tradeRecordApiService.getTradeRecords(itemId);
Map<String, Object> stats = tradeRecordApiService.getTradeRecordStatistics(response);

System.out.println("Total de records: " + stats.get("totalRecords"));
System.out.println("Preço médio: $" + stats.get("averagePrice"));
System.out.println("Preço médio Steam: $" + stats.get("averageSteamPrice"));
System.out.println("Upgrades: " + stats.get("upgradeCount"));
System.out.println("Reversables: " + stats.get("reversableCount"));
```

## Estrutura dos Dados

### TradeRecordResponseDTO
```java
{
  "tradeRecord": [
    {
      "item": { ... },
      "upgrade": false,
      "reversable": false,
      "createdAt": "2021-09-15T00:27:22.963Z",
      "updatedAt": "2021-09-15T00:27:22.963Z"
    }
  ]
}
```

### TradeItemDTO
```java
{
  "appID": 730,
  "contextID": 2,
  "assetid": "23341377131",
  "classid": "2966473881",
  "instanceid": "188530139",
  "icon_url": "...",
  "name": "Faca Ursus (★) | Aquecimento de Aço",
  "market_hash_name": "★ Ursus Knife | Case Hardened (Battle-Scarred)",
  "price": 513,
  "steamPrice": 686.07,
  "wear_data": { ... },
  "stickers": [ ... ]
}
```

## Tratamento de Erros

O service trata erros de forma robusta:

1. **Erro de Conexão**: Captura exceções de rede
2. **Erro de Deserialização**: Trata erros de JSON
3. **Busca Múltipla**: Continua processando outros itens mesmo se um falhar
4. **Logs**: Registra erros para debugging

## Configuração

O service utiliza as mesmas configurações da API principal:

```properties
dashskins.api.base-url=https://dashskins.com.br
dashskins.api.timeout=30000
```

## Referências

- [TradeRecordApiService.java](mdc:src/main/java/com/dash/dash_analitics/service/TradeRecordApiService.java) - Service principal
- [TradeRecordController.java](mdc:src/main/java/com/dash/dash_analitics/controller/TradeRecordController.java) - Controller REST
- [TradeRecordServiceExample.java](mdc:src/main/java/com/dash/dash_analitics/example/TradeRecordServiceExample.java) - Exemplos de uso


