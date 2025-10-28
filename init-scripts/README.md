# Scripts de Inicialização do Banco

Este diretório contém scripts SQL que serão executados automaticamente quando o container PostgreSQL for criado pela primeira vez.

## Como Funciona

Os scripts neste diretório são executados em ordem alfabética quando o banco de dados é inicializado pela primeira vez.

## Estrutura Recomendada

- `01-create-schema.sql` - Criação de schemas
- `02-create-tables.sql` - Criação de tabelas
- `03-insert-data.sql` - Inserção de dados iniciais
- `04-create-indexes.sql` - Criação de índices

## Nota

Por enquanto, este diretório está vazio pois ainda não criamos entidades JPA. Quando as entidades forem criadas, os scripts de inicialização podem ser adicionados aqui.


