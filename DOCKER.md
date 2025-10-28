# Docker Setup - Dash Analytics

Este documento explica como configurar e executar o projeto Dash Analytics usando Docker.

## 📋 Pré-requisitos

- Docker Desktop instalado e rodando
- Docker Compose (incluído no Docker Desktop)

## 🚀 Início Rápido

### 1. Iniciar os Containers

**Windows (PowerShell):**
```powershell
.\scripts\docker-start.ps1
```

**Linux/Mac:**
```bash
./scripts/docker-start.sh
```

**Ou manualmente:**
```bash
docker-compose up --build -d
```

### 2. Verificar Status

```bash
docker-compose ps
```

### 3. Visualizar Logs

```bash
# Todos os containers
docker-compose logs -f

# Apenas a aplicação
docker-compose logs -f app

# Apenas o banco de dados
docker-compose logs -f postgres
```

### 4. Parar os Containers

**Windows (PowerShell):**
```powershell
.\scripts\docker-stop.ps1
```

**Linux/Mac:**
```bash
./scripts/docker-stop.sh
```

**Ou manualmente:**
```bash
docker-compose down
```

## 🏗️ Estrutura dos Containers

### PostgreSQL Database
- **Container**: `dash-analytics-postgres`
- **Porta**: `5432`
- **Banco**: `dash_analytics`
- **Usuário**: `dash_user`
- **Senha**: `dash_password`

### Spring Boot Application
- **Container**: `dash-analytics-app`
- **Porta**: `8080`
- **Perfil**: `docker`
- **Debug Port**: `5005`

## 🔧 Configurações

### Variáveis de Ambiente

As configurações são gerenciadas através de arquivos de propriedades:

- `application.properties` - Configuração local
- `application-docker.properties` - Configuração Docker

### Volumes

- `postgres_data` - Dados persistentes do PostgreSQL
- `init-scripts` - Scripts de inicialização do banco

## 🐛 Troubleshooting

### Container não inicia

1. Verificar se o Docker está rodando:
   ```bash
   docker info
   ```

2. Verificar logs de erro:
   ```bash
   docker-compose logs app
   ```

3. Reconstruir containers:
   ```bash
   docker-compose down
   docker-compose up --build
   ```

### Problemas de Conexão com Banco

1. Verificar se o PostgreSQL está rodando:
   ```bash
   docker-compose ps postgres
   ```

2. Testar conexão:
   ```bash
   docker exec -it dash-analytics-postgres psql -U dash_user -d dash_analytics
   ```

### Limpar Tudo

```bash
# Parar e remover containers
docker-compose down

# Remover volumes (CUIDADO: apaga dados)
docker-compose down -v

# Remover imagens
docker-compose down --rmi all
```

## 📊 Monitoramento

### Status dos Containers
```bash
docker-compose ps
```

### Uso de Recursos
```bash
docker stats
```

### Logs em Tempo Real
```bash
docker-compose logs -f
```

## 🔗 URLs de Acesso

- **Aplicação**: http://localhost:8080
- **Banco de Dados**: localhost:5432
- **Debug (se habilitado)**: localhost:5005

## 📝 Comandos Úteis

```bash
# Entrar no container da aplicação
docker exec -it dash-analytics-app bash

# Entrar no container do PostgreSQL
docker exec -it dash-analytics-postgres psql -U dash_user -d dash_analytics

# Reiniciar apenas a aplicação
docker-compose restart app

# Reiniciar apenas o banco
docker-compose restart postgres

# Ver logs de um serviço específico
docker-compose logs -f app
docker-compose logs -f postgres
```

## 🚨 Notas Importantes

1. **Dados Persistentes**: Os dados do PostgreSQL são mantidos no volume `postgres_data`
2. **Rede**: Os containers se comunicam através da rede `dash-network`
3. **Portas**: Certifique-se de que as portas 8080 e 5432 estão livres
4. **Perfis**: A aplicação usa o perfil `docker` quando executada no container


