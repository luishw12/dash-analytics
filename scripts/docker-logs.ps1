# Script PowerShell para visualizar logs dos containers

Write-Host "📝 Visualizando logs dos containers do Dash Analytics..." -ForegroundColor Cyan

# Verificar se há argumentos
if ($args.Count -eq 0) {
    # Mostrar logs de todos os containers
    docker-compose logs -f
} else {
    # Mostrar logs de um container específico
    docker-compose logs -f $args[0]
}


