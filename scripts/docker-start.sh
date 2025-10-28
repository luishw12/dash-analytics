#!/bin/bash

# Script para iniciar os containers do Docker Compose

echo "🚀 Iniciando containers do Dash Analytics..."

# Verificar se o Docker está rodando
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker não está rodando. Por favor, inicie o Docker primeiro."
    exit 1
fi

# Parar containers existentes
echo "🛑 Parando containers existentes..."
docker-compose down

# Construir e iniciar os containers
echo "🔨 Construindo e iniciando containers..."
docker-compose up --build -d

# Aguardar o banco de dados estar pronto
echo "⏳ Aguardando o banco de dados estar pronto..."
sleep 10

# Verificar status dos containers
echo "📊 Status dos containers:"
docker-compose ps

echo "✅ Containers iniciados com sucesso!"
echo "🌐 Aplicação disponível em: http://localhost:8080"
echo "🗄️  Banco de dados disponível em: localhost:5432"
echo "📝 Para ver os logs: docker-compose logs -f"


