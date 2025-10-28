#!/bin/bash

# Script para visualizar logs dos containers

echo "📝 Visualizando logs dos containers do Dash Analytics..."

# Verificar se há argumentos
if [ $# -eq 0 ]; then
    # Mostrar logs de todos os containers
    docker-compose logs -f
else
    # Mostrar logs de um container específico
    docker-compose logs -f $1
fi


