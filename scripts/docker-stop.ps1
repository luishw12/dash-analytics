# Script PowerShell para parar os containers do Docker Compose

Write-Host "🛑 Parando containers do Dash Analytics..." -ForegroundColor Yellow

# Parar containers
docker-compose down

Write-Host "✅ Containers parados com sucesso!" -ForegroundColor Green


