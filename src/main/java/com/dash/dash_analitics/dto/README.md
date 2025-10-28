# DTOs para API de Itens

Este diretório contém os DTOs (Data Transfer Objects) criados para mapear o response da API de itens.

## Estrutura dos DTOs

### 1. ItemResponseDTO
DTO principal que representa o response completo da API, contendo:
- `results`: Lista de itens
- `count`: Total de itens disponíveis
- `page`: Página atual
- `limit`: Limite de itens por página
- `query`: Parâmetros de consulta utilizados

### 2. ItemDTO
DTO para representar um item individual, contendo:
- Informações básicas: `id`, `name`, `marketHashName`, `type`, `color`, `rarity`
- Informações do item: `itemType`, `weapon`, `itemset`, `quality`, `exterior`
- Informações do bot: `bot` (BotDTO)
- URLs e IDs: `iconUrl`, `assetid`, `appID`, `contextID`
- Listas: `descriptions`, `actions`, `stickers`
- Dados de desgaste: `wearData` (WearDataDTO)
- Informações de preço: `price`, `steamPrice`, `discount`
- Metadados: `listed`, `availableAt`, `version`, `bumpedAt`
- Charm: `charm` (CharmDTO)

### 3. DTOs de Objetos Aninhados

#### BotDTO
Informações do bot que possui o item:
- `id`: ID do bot
- `steamID64`: Steam ID do bot

#### DescriptionDTO
Descrições do item:
- `type`: Tipo da descrição (html)
- `value`: Conteúdo da descrição
- `name`: Nome da descrição
- `color`: Cor da descrição

#### ActionDTO
Ações disponíveis para o item:
- `type`: Tipo da ação
- `name`: Nome da ação
- `link`: Link da ação

#### StickerDTO
Adesivos do item:
- `name`: Nome do adesivo
- `image`: URL da imagem do adesivo

#### CharmDTO
Charm do item:
- `slot`: Slot do charm
- `marketHashName`: Nome do mercado
- `image`: URL da imagem
- `name`: Nome do charm
- `film`: Filme do charm

### 4. DTOs de Dados de Desgaste

#### WearDataDTO
Dados de desgaste do item:
- `stickers`: Lista de adesivos com dados de desgaste
- `keychains`: Lista de chaveiros
- `defindex`: Índice de definição
- `floatvalue`: Valor float do desgaste
- `image`: URL da imagem
- `paintindex`: Índice da pintura
- `paintseed`: Semente da pintura
- `quality`: Qualidade
- `rarity`: Raridade

#### WearStickerDTO
Adesivos com dados de desgaste:
- `stickerId`: ID do adesivo
- `slot`: Slot do adesivo
- `wear`: Nível de desgaste
- `codename`: Código do adesivo
- `material`: Material do adesivo
- `name`: Nome do adesivo
- `scale`: Escala
- `rotation`: Rotação
- `offsetX`, `offsetY`: Deslocamentos

### 5. QueryDTO
Parâmetros de consulta da API:
- `search`: Termo de busca
- `itemType`: Tipo do item
- `rarity`: Raridade
- `itemset`: Conjunto de itens
- `exterior`: Exterior
- `weapon`: Arma
- `hasSticker`: Tem adesivo
- `hasCharm`: Tem charm
- `hasStatTrak`: Tem StatTrak
- `isSouvenir`: É lembrança
- `isInstant`: É instantâneo
- `priceMin`, `priceMax`: Faixa de preço
- `page`: Página
- `limit`: Limite
- `timestamp`: Timestamp

## Uso

Para usar estes DTOs, você pode deserializar o JSON da API diretamente para o `ItemResponseDTO`:

```java
ObjectMapper mapper = new ObjectMapper();
ItemResponseDTO response = mapper.readValue(jsonString, ItemResponseDTO.class);
```

Todos os DTOs utilizam anotações `@JsonProperty` do Jackson para mapear corretamente os campos do JSON para as propriedades Java.

## DTOs de Trade Records

### TradeRecordResponseDTO
Response principal da API de trade records:

```java
@JsonProperty("tradeRecord")
private List<TradeRecordDTO> tradeRecord;
```

### TradeRecordDTO
DTO para um trade record individual:

```java
@JsonProperty("item")
private TradeItemDTO item;

@JsonProperty("upgrade")
private Boolean upgrade;

@JsonProperty("reversable")
private Boolean reversable;

@JsonProperty("createdAt")
private String createdAt;

@JsonProperty("updatedAt")
private String updatedAt;
```

### TradeItemDTO
DTO para item dentro de um trade record:

```java
@JsonProperty("appID")
private Integer appID;

@JsonProperty("contextID")
private Integer contextID;

@JsonProperty("assetid")
private String assetid;

@JsonProperty("classid")
private String classid;

@JsonProperty("instanceid")
private String instanceid;

@JsonProperty("icon_url")
private String iconUrl;

@JsonProperty("name")
private String name;

@JsonProperty("market_hash_name")
private String marketHashName;

@JsonProperty("price")
private Double price;

@JsonProperty("steamPrice")
private Double steamPrice;

@JsonProperty("wear_data")
private TradeWearDataDTO wearData;

@JsonProperty("stickers")
private List<TradeStickerDTO> stickers;
```

### TradeWearDataDTO
DTO para wear data dentro de um trade item:

```java
@JsonProperty("stickers")
private List<TradeWearStickerDTO> stickers;

@JsonProperty("keychains")
private List<Integer> keychains;

@JsonProperty("defindex")
private Integer defindex;

@JsonProperty("floatvalue")
private Double floatvalue;

@JsonProperty("image")
private String image;

@JsonProperty("paintindex")
private Integer paintindex;

@JsonProperty("paintseed")
private Integer paintseed;

@JsonProperty("quality")
private Integer quality;

@JsonProperty("rarity")
private Integer rarity;
```

### TradeStickerDTO e TradeWearStickerDTO
DTOs para stickers em trade records:

```java
@JsonProperty("type")
private String type;

@JsonProperty("value")
private String value;
```
