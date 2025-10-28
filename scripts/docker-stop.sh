#!/bin/bash

# Script para parar os containers do Docker Compose

echo "🛑 Parando containers do Dash Analytics..."

# Parar containers
docker-compose down

echo "✅ Containers parados com sucesso!"


