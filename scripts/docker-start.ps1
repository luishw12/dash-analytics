# Script PowerShell para iniciar os containers do Docker Compose

Write-Host "🚀 Iniciando containers do Dash Analytics..." -ForegroundColor Green

# Verificar se o Docker está rodando
try {
    docker info | Out-Null
} catch {
    Write-Host "❌ Docker não está rodando. Por favor, inicie o Docker primeiro." -ForegroundColor Red
    exit 1
}

# Parar containers existentes
Write-Host "🛑 Parando containers existentes..." -ForegroundColor Yellow
docker-compose down

# Construir e iniciar os containers
Write-Host "🔨 Construindo e iniciando containers..." -ForegroundColor Yellow
docker-compose up --build -d

# Aguardar o banco de dados estar pronto
Write-Host "⏳ Aguardando o banco de dados estar pronto..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# Verificar status dos containers
Write-Host "📊 Status dos containers:" -ForegroundColor Cyan
docker-compose ps

Write-Host "✅ Containers iniciados com sucesso!" -ForegroundColor Green
Write-Host "🌐 Aplicação disponível em: http://localhost:8080" -ForegroundColor Cyan
Write-Host "🗄️  Banco de dados disponível em: localhost:5432" -ForegroundColor Cyan
Write-Host "📝 Para ver os logs: docker-compose logs -f" -ForegroundColor Cyan


